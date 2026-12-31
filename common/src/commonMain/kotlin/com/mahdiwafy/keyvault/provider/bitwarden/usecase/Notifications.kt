package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.NotificationsWorker
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.authrequest.AuthRequestRepository
import com.mahdiwafy.keyvault.common.service.connectivity.ConnectivityService
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.directorywatcher.FileWatchEvent
import com.mahdiwafy.keyvault.common.service.directorywatcher.FileWatcherService
import com.mahdiwafy.keyvault.common.service.file.FileAccessToken
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.DeviceIdUseCase
import com.mahdiwafy.keyvault.common.usecase.QueueSyncAll
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.common.util.ReconnectBackoff
import com.mahdiwafy.keyvault.common.util.withRunForever
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.core.store.bitwarden.FileLocation
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import com.mahdiwafy.keyvault.platform.recordException
import com.mahdiwafy.keyvault.provider.bitwarden.api.NotificationsHubMessageAction
import com.mahdiwafy.keyvault.provider.bitwarden.api.notificationsHub
import com.mahdiwafy.keyvault.provider.bitwarden.api.resolveNotificationsHubMessageAction
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.notifications.NotificationsHubConnector
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.notifications.NotificationsHubPolicy
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.notifications.NotificationsHubStatusLogger
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.notifications.NotificationsHubSupervisor
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.notifications.NotificationsHubTokenProvider
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.notifications.NotificationsHubTokenProviderImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.getAndUpdateUserTokenWithLock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlin.time.TimeSource

/**
 * @author Wafy
 */
class NotificationsImpl internal constructor(
    private val tokenRepository: ServiceTokenRepository,
    private val logRepository: LogRepository,
    private val deviceIdUseCase: DeviceIdUseCase,
    base64Service: Base64Service,
    private val connectivityService: ConnectivityService,
    private val fileWatcherService: FileWatcherService,
    json: Json,
    httpClientProvider: BitwardenHttpClientProvider,
    db: VaultDatabaseManager,
    private val queueSyncById: QueueSyncById,
    private val queueSyncAll: QueueSyncAll,
    private val authRequestRepository: AuthRequestRepository,
    private val hubConnector: NotificationsHubConnector = NotificationsHubConnector { user, onConnected, onMessage ->
        notificationsHub(
            user = user,
            httpClient = httpClientProvider.client(user.env.back()),
            onConnected = onConnected,
            onMessage = onMessage,
            onHeartbeat = {},
        )
    },
    private val hubTokenProvider: NotificationsHubTokenProvider = NotificationsHubTokenProviderImpl(
        refresh = { user ->
            getAndUpdateUserTokenWithLock(
                base64Service = base64Service,
                httpClient = httpClientProvider.client(user.env.back()),
                json = json,
                db = db,
                user = user,
            )
        },
    ),
    private val hubPolicyFactory: () -> NotificationsHubPolicy = { NotificationsHubPolicy() },
    private val hubTimeSource: TimeSource.WithComparableMarks = TimeSource.Monotonic,
) : NotificationsWorker {
    companion object {
        private const val TAG = "Notifications"

        private const val ACCOUNT_REMOVAL_DELAY_MS = 5_000L
    }

    private class ActiveAccountEntry(
        val key: ServiceToken,
        val job: Job?,
    )

    internal class ActiveAccountsController(
        private val scope: CoroutineScope,
        private val removalDelayMs: Long = ACCOUNT_REMOVAL_DELAY_MS,
        /** Launches the job of an account, or returns `null` if it has none. */
        private val launchJob: (ServiceToken) -> Job?,
    ) {
        private val mutex = Mutex()

        private val activeEntries = mutableMapOf<String, ActiveAccountEntry>()

        private val pendingRemovalJobs = mutableMapOf<String, Job>()

        suspend fun reconcile(accounts: List<ServiceToken>) {
            val jobsToCancel = mutableListOf<Job>()
            val accountIds = accounts
                .mapTo(mutableSetOf()) { it.id }

            mutex.withLock {
                accounts.forEach { account ->
                    pendingRemovalJobs
                        .remove(account.id)
                        ?.cancel()

                    val key = account.toConnectionKey()
                    val existingEntry = activeEntries[account.id]
                    if (existingEntry?.key == key) {
                        return@forEach
                    }

                    existingEntry?.job?.let(jobsToCancel::add)
                    activeEntries[account.id] = ActiveAccountEntry(
                        key = key,
                        job = launchJob(account),
                    )
                }

                activeEntries.entries
                    .toList()
                    .forEach { (id, entry) ->
                        val removed = id !in accountIds
                        if (!removed || id in pendingRemovalJobs) {
                            return@forEach
                        }

                        pendingRemovalJobs[id] = scope.launch {
                            delay(removalDelayMs)
                            cancelIfStillRemoved(id, entry)
                        }
                    }
            }

            jobsToCancel.forEach { it.cancel() }
        }

        private suspend fun cancelIfStillRemoved(
            id: String,
            entry: ActiveAccountEntry,
        ) {
            val self = currentCoroutineContext()[Job] ?: return
            var jobToCancel: Job? = null

            mutex.withLock {
                if (pendingRemovalJobs[id] !== self) {
                    return
                }

                pendingRemovalJobs.remove(id)
                val currentEntry = activeEntries[id]
                if (currentEntry === entry) {
                    activeEntries.remove(id)
                    jobToCancel = entry.job
                }
            }

            jobToCancel?.cancel()
        }
    }

    override fun launch(scope: CoroutineScope): Job = scope.launch {
        val subScope = this + SupervisorJob(parent = coroutineContext[Job])

        // Each get() call starts its own database subscription,
        // share one between the reconciliation and all the jobs.
        val tokens = tokenRepository.get()

        fun launchJob(
            user: BitwardenToken,
        ): Job = subScope.launch {
            val accountScope = this
            val accountId = AccountId(user.id)

            fun launchSyncById() {
                queueSyncById(accountId)
                    .launchIn(accountScope)
            }

            fun launchRefreshAuthRequests() {
                ioEffect { authRequestRepository.refresh(accountId) }
                    .attempt()
                    .launchIn(accountScope)
            }

            val currentDeviceId = runCatching {
                deviceIdUseCase().bind()
            }.getOrNull()
            val account = tokens
                .map { accounts ->
                    accounts.firstOrNull { it.id == user.id } as? BitwardenToken
                }
            val supervisor = NotificationsHubSupervisor(
                account = account,
                connectivity = connectivityService,
                tokenProvider = hubTokenProvider,
                connector = hubConnector,
                policy = hubPolicyFactory(),
                onReconnected = {
                    // After a successful re-connect we want to immediately
                    // sync the account. We do not know what has happened in-between
                    // the syncs.
                    launchSyncById()
                    // The server does not repeat the access requests
                    // it announced while the app was not connected,
                    // so reload them.
                    launchRefreshAuthRequests()
                },
                onMessage = {
                    val action = resolveNotificationsHubMessageAction(
                        message = it,
                        currentDeviceId = currentDeviceId,
                    )
                    when (action) {
                        NotificationsHubMessageAction.Sync -> {
                            launchSyncById()
                        }

                        NotificationsHubMessageAction.LogOut -> {
                            logRepository.post(
                                tag = TAG,
                                message = "Received log out notification.",
                            )
                            launchSyncById()
                        }

                        NotificationsHubMessageAction.Ignore -> Unit

                        is NotificationsHubMessageAction.AuthRequest,
                        is NotificationsHubMessageAction.AuthResponse,
                        -> launchRefreshAuthRequests()
                    }
                },
                timeSource = hubTimeSource,
            )
            val statusLogger = NotificationsHubStatusLogger(
                logRepository = logRepository,
                tag = TAG,
            )
            val statusJob = supervisor.status
                .onEach(statusLogger::log)
                .launchIn(accountScope)
            val result = runCatching {
                supervisor.run()
            }
            statusJob.cancel()
            result.onFailure {
                if (it is CancellationException) {
                    return@onFailure
                }

                recordException(it)
            }
        }

        fun launchJob(
            user: KeePassToken,
        ): Job = subScope.launch {
            val accountScope = this

            // We can only subscribe to the file
            // URIs, ignore remote locations.
            val location = user.database.location as? FileLocation.Local
                ?: return@launch

            val reconnectBackoff = ReconnectBackoff()
            reconnectBackoff.withRunForever {
                val dbChangedFlow = fileWatcherService.uriChangedFlow(
                    uri = location.uri,
                    accessToken = location.accessToken?.let(::FileAccessToken),
                )
                    .filter { it.kind != FileWatchEvent.Kind.INITIALIZED }
                    .debounce(1000L)
                dbChangedFlow
                    .onEach {
                        this.reset()

                        val accountId = AccountId(user.id)
                        queueSyncById(accountId)
                            .launchIn(accountScope)
                    }
                    .collect()
            }
        }

        val accountsController = ActiveAccountsController(
            scope = subScope,
            launchJob = { account ->
                when (account) {
                    is BitwardenToken -> launchJob(account)
                    is KeePassToken -> launchJob(account)
                    // A native account has no server to listen to.
                    is NativeAccountToken -> null
                }
            },
        )

        // Connect to each account's notifications service. Try to
        // keep the not-changed accounts active.
        tokens
            .onEach { accountsController.reconcile(it) }
            .catch { e ->
                if (e is CancellationException) {
                    throw e
                }

                logRepository.add(
                    tag = TAG,
                    message = "Notifications token stream failed: ${e.message.orEmpty()}",
                )
                recordException(e)
            }
            .launchIn(this)

        // On start sync all the accounts.
        queueSyncAll()
            .attempt() // ignore crashes
            .launchIn(this)
    }
}

/**
 * The parts of an account that its notifications job depends on. A
 * Bitwarden job reads the latest token on its own, so a token refresh
 * must not restart it.
 */
private fun ServiceToken.toConnectionKey(): ServiceToken = when (this) {
    is BitwardenToken -> copy(token = null)
    is KeePassToken -> this
    is NativeAccountToken -> this
}
