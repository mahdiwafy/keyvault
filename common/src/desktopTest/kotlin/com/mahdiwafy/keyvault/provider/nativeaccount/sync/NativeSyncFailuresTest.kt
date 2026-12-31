package com.mahdiwafy.keyvault.provider.nativeaccount.sync

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.AccountTask
import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.DAppUpdate
import com.mahdiwafy.keyvault.common.model.DFolder
import com.mahdiwafy.keyvault.common.model.DProfile
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.DSyncStatus
import com.mahdiwafy.keyvault.common.model.SyncFailureCause
import com.mahdiwafy.keyvault.common.model.SyncRecovery
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryBridge
import com.mahdiwafy.keyvault.common.service.permission.PermissionService
import com.mahdiwafy.keyvault.common.service.permission.PermissionState
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdate
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetFolders
import com.mahdiwafy.keyvault.common.usecase.GetLocalNetworkAccessHint
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetSends
import com.mahdiwafy.keyvault.common.usecase.Watchdog
import com.mahdiwafy.keyvault.common.usecase.WatchdogImpl
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.GetSyncStatusImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenMeta
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenMetaRepositoryImpl
import com.mahdiwafy.keyvault.feature.auth.keyvault.keyvaultTestProxy
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync.NativeSyncHeadline
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync.NativeSyncInputs
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync.nativeSyncModel
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetMetasImpl
import com.mahdiwafy.keyvault.provider.keyvault.transport.RelayError
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostAnswer
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeExchangeResult
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeAccountPeople
import com.mahdiwafy.keyvault.provider.nativeaccount.testNativeBlobStore
import com.mahdiwafy.keyvault.provider.nativeaccount.testNativeCrypto
import com.mahdiwafy.keyvault.provider.nativeaccount.usecase.SyncByNativeAccountTokenImpl
import com.mahdiwafy.keyvault.keyvault.test.RecordingLogRepository
import com.mahdiwafy.keyvault.keyvault.test.createAccount
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.time.Duration.Companion.seconds

/**
 * What the sync of a native account keeps of how it ended: a failure until a sync ends well, and
 * nothing of a sync that its caller or the vault's lock ended.
 */
@Suppress("TooManyFunctions") // One test for each way a sync ends, and the helpers they share.
class NativeSyncFailuresTest {
    private val device = firstDevice("A")
    private val failures = NativeSyncFailures()
    private val session = Job()
    private val logs = RecordingLogRepository()

    /** What the links do in the next sync. */
    private var exchange: suspend () -> NativeExchangeResult = { NativeExchangeResult(done = true) }

    private fun sync(watchdog: Watchdog? = null) = SyncByNativeAccountTokenImpl(
        db = device.manager,
        crypto = testNativeCrypto,
        clock = device.clock,
        blobs = testNativeBlobStore(device.manager),
        links = { exchange() },
        watchdog = watchdog,
        failures = failures,
        logRepository = logs,
        session = session,
    )

    @Test
    fun `a sync that threw leaves a failure to retry, and one that ends well takes it away`() = runBlocking {
        val sync = sync()
        val broken = IllegalStateException("room 1f2e of Ann")
        exchange = { throw broken }
        assertSame(broken, assertFailsWith<IllegalStateException> { sync(device.token).bind() })
        assertEquals(SyncFailureCause.SYNC.code, runFailure()?.causeCode)
        // Neither the row nor the log says what the exception said.
        assertNull(runFailure()?.reason)
        assertEquals(listOf("Failed to sync a native account: IllegalStateException"), logs.messages)

        // Not at the start of the next one, which may fail too.
        var during: BitwardenMeta.LastSyncResult.Failure? = null
        exchange = {
            during = runFailure()
            // It met nobody: a normal end.
            NativeExchangeResult(done = false)
        }
        sync(device.token).bind()
        assertNotNull(during)
        assertNull(runFailure())
    }

    @Test
    fun `a sync whose local part threw leaves a failure too`() = runBlocking {
        device.manager.failNext("Sync.native", IllegalStateException("broken"))
        assertFailsWith<IllegalStateException> { sync()(device.token).bind() }
        assertEquals(SyncFailureCause.SYNC.code, runFailure()?.causeCode)
    }

    @Test
    fun `the failure is there before the sync counts as ended`() = runBlocking<Unit> {
        var atEnd: BitwardenMeta.LastSyncResult.Failure? = null
        val watchdog = object : Watchdog {
            override fun <T> track(
                accountIdSet: Set<AccountId>,
                accountTask: AccountTask,
                io: IO<T>,
            ): IO<T> = ioEffect {
                try {
                    io.bind()
                } finally {
                    atEnd = runFailure()
                }
            }
        }
        exchange = { error("broken") }
        assertFailsWith<IllegalStateException> { sync(watchdog)(device.token).bind() }
        assertNotNull(atEnd)
    }

    @Test
    fun `a caller that cancels its sync leaves no failure, and takes none away`() = runBlocking {
        val sync = sync()
        suspend fun cancelOne() {
            val started = CompletableDeferred<Unit>()
            exchange = {
                started.complete(Unit)
                awaitCancellation()
            }
            val caller = async(start = CoroutineStart.UNDISPATCHED) { sync(device.token).bind() }
            started.await()
            caller.cancel()
            assertFailsWith<CancellationException> { caller.await() }
        }
        cancelOne()
        assertNull(runFailure())

        val before = failOnce(sync)
        cancelOne()
        assertEquals(before, runFailure())
    }

    @Test
    fun `the lock of the vault leaves no failure, whatever the sync threw as its database closed`() = runBlocking {
        exchange = {
            session.cancel()
            error("The database is closed")
        }
        assertFailsWith<IllegalStateException> { sync()(device.token).bind() }
        assertNull(runFailure())
        assertEquals(emptyList(), logs.messages)
    }

    @Test
    fun `a sync the lock caught as it ended takes no failure away`() = runBlocking {
        val sync = sync()
        val before = failOnce(sync)
        exchange = {
            session.cancel()
            NativeExchangeResult(done = false)
        }
        sync(device.token).bind()
        assertEquals(before, runFailure())
    }

    @Test
    fun `a cancellation of a library is a failure, and reaches the caller`() = runBlocking {
        val closed = CancellationException("closed by a library")
        exchange = { throw closed }
        val thrown = runCatching { sync()(device.token).bind() }.exceptionOrNull()
        assertSame(closed, thrown)
        assertEquals(SyncFailureCause.SYNC.code, runFailure()?.causeCode)
    }

    @Test
    fun `a format this version cannot read is a failure of its own, and the account stays as it was`() = runBlocking {
        val sync = sync()
        sync(device.token).bind()
        val row = metaRow()
        exchange = { error("The links must not run") }
        for (format in listOf(null, 2uL)) {
            failures.recordRun(device.accountId, null)
            sync(device.token.copy(format = format)).bind()
            assertEquals(SyncFailureCause.VAULT_FORMAT.code, runFailure()?.causeCode)
        }
        assertEquals(row, metaRow())
        assertEquals(emptyList(), logs.messages)
    }

    @Test
    fun `the sync status fails with a sync that threw, and is up to date after the next one`() = runBlocking<Unit> {
        val watchdog = WatchdogImpl(LogRepositoryBridge(emptyList()))
        val window = CoroutineScope(Job() + Dispatchers.Default)
        try {
            val sync = sync(watchdog)
            val status = syncStatus(watchdog, window)
            sync(device.token).bind()
            assertEquals(DSyncStatus.State.UP_TO_DATE, status.first().state)

            val failed = failOnce(sync)
            val seen = withTimeout(30.seconds) { status.first { it.state == DSyncStatus.State.FAILED } }
            val issue = DSyncStatus.Issue.SyncFailed(
                accountId = AccountId(device.accountId),
                reason = null,
                recovery = SyncRecovery.RETRY,
                cause = SyncFailureCause.SYNC,
            )
            assertEquals(listOf<DSyncStatus.Issue>(issue), seen.issues)
            assertEquals(failed.timestamp, seen.accounts.single().failure?.timestamp)
            // The retry is a sync like any other.
            assertEquals(listOf(AccountId(device.accountId)), seen.manualSyncAccountIds)

            exchange = { NativeExchangeResult(done = false) }
            sync(device.token).bind()
            withTimeout(30.seconds) { status.first { it.state == DSyncStatus.State.UP_TO_DATE } }
        } finally {
            window.cancel()
        }
    }

    @Test
    fun `the sync status fails while the relay is out of reach, and offers a retry`() = runBlocking<Unit> {
        val watchdog = WatchdogImpl(LogRepositoryBridge(emptyList()))
        val window = CoroutineScope(Job() + Dispatchers.Default)
        try {
            val sync = sync(watchdog)
            sync(device.token).bind()
            val status = syncStatus(watchdog, window)
            val relay = BitwardenMeta.LastSyncResult.Failure(
                timestamp = device.clock.now(),
                causeCode = SyncFailureCause.RELAY_BUSY.code,
            )
            failures.recordRelay(device.accountId, relay)
            // A sync that ends well says nothing of the relay.
            sync(device.token).bind()
            val seen = withTimeout(30.seconds) { status.first { it.state == DSyncStatus.State.FAILED } }
            val issue = DSyncStatus.Issue.SyncFailed(
                accountId = AccountId(device.accountId),
                reason = null,
                recovery = SyncRecovery.RETRY,
                cause = SyncFailureCause.RELAY_BUSY,
            )
            assertEquals(listOf<DSyncStatus.Issue>(issue), seen.issues)
            assertEquals(listOf(AccountId(device.accountId)), seen.manualSyncAccountIds)

            failures.recordRelay(device.accountId, null)
            withTimeout(30.seconds) { status.first { it.state == DSyncStatus.State.UP_TO_DATE } }
        } finally {
            window.cancel()
        }
    }

    @Test
    fun `every relay error has a cause`() {
        val causes = mapOf(
            SyncFailureCause.RELAY_INCOMPATIBLE to listOf(RelayError.Incompatible),
            SyncFailureCause.RELAY_NETWORK to
                listOf(RelayError.Network, RelayError.NotConnected, RelayError.Timeout),
            SyncFailureCause.RELAY_REFUSED to
                listOf(RelayError.Unauthorized, RelayError.Http(401), RelayError.Http(403)),
            SyncFailureCause.RELAY_BUSY to listOf(
                RelayError.RateLimited,
                RelayError.TooManyConnections,
                RelayError.RoomFull,
                RelayError.TooManyRooms,
            ),
            SyncFailureCause.RELAY_OTHER to listOf(
                RelayError.FrameTooBig,
                RelayError.BadFrame,
                RelayError.NotJoined,
                RelayError.UnknownType,
                RelayError.SlowConsumer,
                RelayError.Http(503),
                RelayError.Unknown("later"),
            ),
        )
        causes.forEach { (cause, errors) -> errors.forEach { assertEquals(cause, it.cause, "$it") } }
    }

    @Test
    fun `a removed device says so also where its sync threw, in the status and on the card`() = runBlocking<Unit> {
        pairDevice(device, "B")
        assertIs<NativeHostAnswer.Signed>(device.removeDevice(device.device))
        val watchdog = WatchdogImpl(LogRepositoryBridge(emptyList()))
        val window = CoroutineScope(Job() + Dispatchers.Default)
        try {
            val threw = failOnce(sync(watchdog))
            val seen = withTimeout(30.seconds) {
                syncStatus(watchdog, window).first { it.state == DSyncStatus.State.FAILED }
            }
            val issue = DSyncStatus.Issue.SyncFailed(
                accountId = AccountId(device.accountId),
                reason = null,
                recovery = SyncRecovery.REVIEW,
                cause = SyncFailureCause.DEVICE_REMOVED,
            )
            assertEquals(listOf<DSyncStatus.Issue>(issue), seen.issues)
            assertEquals(emptyList(), seen.manualSyncAccountIds)

            val now = NativeAccountPeople(device.manager, testNativeCrypto).peopleNow(device.accountId).first()
            val snapshot = NativeSyncSnapshot(syncFailure = threw)
            val model = nativeSyncModel(NativeSyncInputs(device.token, now.people, now.thisDevice, snapshot))
            assertEquals(NativeSyncHeadline.Removed, model?.headline)
        } finally {
            window.cancel()
        }
    }

    private suspend fun runFailure() = failures.runFailure(device.accountId).first()

    /** Runs a [sync] that throws; returns the failure it left. */
    private suspend fun failOnce(sync: SyncByNativeAccountTokenImpl): BitwardenMeta.LastSyncResult.Failure {
        exchange = { error("broken") }
        assertFailsWith<IllegalStateException> { sync(device.token).bind() }
        return assertNotNull(runFailure())
    }

    private fun metaRow() = device.database.metaQueries.getByAccountId(device.accountId).executeAsOne().data_

    /** The sync status of a vault that holds the account alone, over the rows of its database. */
    private fun syncStatus(
        watchdog: WatchdogImpl,
        window: CoroutineScope,
    ) = GetSyncStatusImpl(
        permissionService = keyvaultTestProxy<PermissionService> { _, _ -> flowOf(PermissionState.Granted) },
        getAccounts = keyvaultTestProxy<GetAccounts> { _, _ ->
            flowOf(listOf<DAccount>(createAccount(device.accountId, AccountType.NATIVE)))
        },
        getProfiles = keyvaultTestProxy<GetProfiles> { _, _ -> flowOf(emptyList<DProfile>()) },
        getMetas = GetMetasImpl(
            metaRepository = BitwardenMetaRepositoryImpl(device.manager, Dispatchers.Default),
            windowCoroutineScope = object : WindowCoroutineScope, CoroutineScope by window {},
            driveAvailable = true,
            failures = failures.byAccount,
        ),
        getCiphers = keyvaultTestProxy<GetCiphers> { _, _ -> flowOf(emptyList<DSecret>()) },
        getFolders = keyvaultTestProxy<GetFolders> { _, _ -> flowOf(emptyList<DFolder>()) },
        getSends = keyvaultTestProxy<GetSends> { _, _ -> flowOf(emptyList<DSend>()) },
        syncSupervisor = watchdog,
        getLocalNetworkAccessHint = keyvaultTestProxy<GetLocalNetworkAccessHint> { _, _ -> flowOf(false) },
        getAppUpdate = keyvaultTestProxy<GetAppUpdate> { _, _ -> flowOf<DAppUpdate?>(null) },
    )()
}
