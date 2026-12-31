package com.mahdiwafy.keyvault.provider.keyvault.applink

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.appsync.AppSyncRecorder
import com.mahdiwafy.keyvault.common.service.connectivity.ConnectivityService
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.keyvalue.VaultSettingsKeyValueStore
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.util.CloseActions
import com.mahdiwafy.keyvault.feature.p2psync.crypto.P2pCrypto
import com.mahdiwafy.keyvault.feature.p2psync.enroll.EnrollmentTimings
import com.mahdiwafy.keyvault.feature.p2psync.session.BlobExchange
import com.mahdiwafy.keyvault.feature.p2psync.session.SyncSessionConfig
import com.mahdiwafy.keyvault.feature.p2psync.session.SyncSessionTimings
import com.mahdiwafy.keyvault.feature.p2psync.transport.Compressor
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultAuthorityKeys
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultDeviceFactory
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultRosterAlerts
import com.mahdiwafy.keyvault.provider.keyvault.P2pGroupHosts
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultEnrollmentCoordinator
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultEnrollmentVault
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultMailboxTimings
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultPeerSession
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultRoomConnector
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionDependencies
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionLauncher
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionManagerTimings
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionRegistry
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionStore
import com.mahdiwafy.keyvault.provider.keyvault.session.VaultKeyVaultRelayStorageUse
import com.mahdiwafy.keyvault.provider.keyvault.sync.KeyVaultInbox
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultRelayMailboxes
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Linked apps of one vault session, wired once: the link, its sync passes, the sessions
 * of the sync groups and pairing. The vault session hands the pieces out, see
 * `VaultSyncModule`. [close] it with the session.
 *
 * The sessions and the sync passes depend on each other, so each reaches the other only
 * once it runs. The [registry] and the [sync] own coroutines: they are created on first
 * use.
 *
 * @param queueSync queues a sync pass of the link; by default the [sync] runs it.
 * @param sessionLauncher the sessions a sync pass asks to request the state of their peers
 *   again; by default the [registry].
 * @param relayMailboxes the items each relay keeps for the devices that are offline.
 * @param blobRetryDelayMs how long a device that could not hand a blob over is passed over
 *   for it, see [AppLinkBlobs].
 * @param managerTimings the waits of the session managers.
 * @param enrollmentLingerMs how long a finished pairing stays connected.
 * @param enrollmentTickMs how often a pairing gets a tick.
 */
// A holder of what linked apps need.
@Suppress("LongParameterList")
internal class AppLinkComponents(
    db: VaultDatabaseManager,
    crypto: P2pCrypto,
    cryptoGenerator: CryptoGenerator,
    val authorityKeys: KeyVaultAuthorityKeys,
    settings: VaultSettingsKeyValueStore,
    getPurchased: GetPurchased,
    roomConnector: KeyVaultRoomConnector,
    compressor: Compressor,
    connectivityService: ConnectivityService,
    logRepository: LogRepository,
    rosterAlerts: KeyVaultRosterAlerts = KeyVaultRosterAlerts.NONE,
    sessionTimings: SyncSessionTimings = SyncSessionTimings(),
    maxEnvelopeSize: Int = SyncSessionConfig.MAX_ENVELOPE_SIZE,
    exchangeDeadlineMs: Long = KeyVaultSessionRegistry.EXCHANGE_DEADLINE_MS,
    enrollmentTimings: EnrollmentTimings = KeyVaultEnrollmentCoordinator.DEFAULT_TIMINGS,
    queueSync: (() -> IO<Unit>)? = null,
    sessionLauncher: KeyVaultSessionLauncher? = null,
    now: () -> Instant = { Clock.System.now() },
    maxWordsPerPass: Int = WordlistBlob.MAX_WORDS,
    relayMailboxes: KeyVaultRelayMailboxes = KeyVaultRelayMailboxes.NONE,
    mailboxTimings: KeyVaultMailboxTimings = KeyVaultMailboxTimings(),
    blobRetryDelayMs: Long = AppLinkBlobs.PEER_RETRY_DELAY_MS,
    managerTimings: KeyVaultSessionManagerTimings = KeyVaultSessionManagerTimings(),
    enrollmentLingerMs: Long = KeyVaultEnrollmentCoordinator.LINGER_MS,
    enrollmentTickMs: Long = KeyVaultPeerSession.TICK_MS,
) : AutoCloseable {
    /** The blobs that arrived and no record holds yet. */
    val receivedBlobs = AppLinkReceivedBlobs()

    private val categories = AppSyncCategories.default(
        hashOf = { bytes -> BlobExchange.hashOf(crypto, bytes) },
        received = receivedBlobs,
        sha256 = crypto::sha256,
        now = now,
    )

    val switches = AppSyncSwitches(
        store = settings,
    )

    /** The name and the network settings of this device, for while it is not linked. */
    val deviceSettings = AppLinkDeviceSettings(
        store = settings,
    )

    /** The blobs the records hold, such as the words of the wordlists. */
    val blobs = AppLinkBlobs(
        db = db,
        categories = categories,
        switches = switches,
        received = receivedBlobs,
        queueSync = queueSync ?: { sync.queueSync() },
        retryDelayMs = blobRetryDelayMs,
    )

    /** Records each change of the app's own records, as it is made. */
    val recorder: AppSyncRecorder = AppSyncRecorderImpl(
        categories = categories,
        crypto = crypto,
        logRepository = logRepository,
        now = now,
    )

    val deviceFactory = KeyVaultDeviceFactory(
        cryptoGenerator = cryptoGenerator,
    )

    val service = AppLinkService(
        db = db,
        crypto = crypto,
        cryptoGenerator = cryptoGenerator,
        deviceFactory = deviceFactory,
        authorityKeys = authorityKeys,
        categories = categories,
        switches = switches,
        deviceSettings = deviceSettings,
        objectDownloads = blobs.objectDownloads,
        getPurchased = getPurchased,
        now = now,
    )

    private val host = AppLinkHost(
        db = db,
        categories = categories,
        switches = switches,
        service = service,
        blobs = blobs,
        queue = queueSync ?: { sync.queueSync() },
    )

    /** One host per scope of sync groups. */
    val hosts = P2pGroupHosts(
        db = db,
        hosts = listOf(host),
    )

    val inbox = KeyVaultInbox()

    val sessionStore = KeyVaultSessionStore(
        db = db,
        hosts = hosts,
    )

    val sessionDependencies = KeyVaultSessionDependencies(
        roomConnector = roomConnector,
        store = sessionStore,
        compressor = compressor,
        crypto = crypto,
        inbox = inbox,
        queueSync = { hosts },
        timings = sessionTimings,
        maxEnvelopeSize = maxEnvelopeSize,
        now = now,
        relayMailboxes = relayMailboxes,
        mailboxTimings = mailboxTimings,
        relayStorageUse = VaultKeyVaultRelayStorageUse(
            store = settings,
        ),
        objectDownloads = blobs.objectDownloads,
        managerTimings = managerTimings,
    )

    private val closeActions = CloseActions()

    /** The one owner of the connections of the sync groups. */
    val registry: KeyVaultSessionRegistry by lazy {
        KeyVaultSessionRegistry(
            dependencies = sessionDependencies,
            connectivityService = connectivityService,
            exchangeDeadlineMs = exchangeDeadlineMs,
        ).also { registry -> closeActions.add(registry::close) }
    }

    /** Runs the sync passes of the link. */
    val sync: AppLinkSync by lazy {
        AppLinkSync(
            db = db,
            crypto = crypto,
            inbox = inbox,
            exchange = { registry },
            sessions = { sessionLauncher ?: registry },
            service = service,
            categories = categories,
            switches = switches,
            blobs = blobs,
            logRepository = logRepository,
            rosterAlerts = rosterAlerts,
            now = now,
            maxWordsPerPass = maxWordsPerPass,
        ).also { sync -> closeActions.add(sync::close) }
    }

    val enrollmentVault = KeyVaultEnrollmentVault(
        db = db,
        crypto = crypto,
        deviceFactory = deviceFactory,
        authorityKeys = authorityKeys,
        hosts = hosts,
        now = now,
    )

    val enrollment = KeyVaultEnrollmentCoordinator(
        roomConnector = roomConnector,
        vault = enrollmentVault,
        appLink = service,
        crypto = crypto,
        timings = enrollmentTimings,
        now = now,
        lingerMs = enrollmentLingerMs,
        tickMs = enrollmentTickMs,
    )

    /** Stops the sync passes and the sessions, also those that are first used later. */
    override fun close() = closeActions.close()
}
