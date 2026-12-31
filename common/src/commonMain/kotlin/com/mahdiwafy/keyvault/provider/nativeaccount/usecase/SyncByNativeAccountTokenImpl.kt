package com.mahdiwafy.keyvault.provider.nativeaccount.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.AccountTask
import com.mahdiwafy.keyvault.common.model.SyncFailureCause
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.logging.postFailure
import com.mahdiwafy.keyvault.common.usecase.Watchdog
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenMeta
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.NativeAccountCrypto
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByNativeAccountToken
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.NativeBlobStore
import com.mahdiwafy.keyvault.provider.nativeaccount.hasSupportedFormat
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeLinkExchange
import com.mahdiwafy.keyvault.provider.nativeaccount.store.NativeStatementSnapshots
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSyncFailures
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSyncStatus
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.time.Clock

/**
 * The sync of one native account: a run that ends. It rebuilds the
 * rows where they were made by another rows model, writes the `meta` row, and runs the pass by
 * the clock, which erases what is due, in one transaction under the lock.
 * Then it sweeps the account's blob files. Then, where the device has
 * peers and a network, it meets them through [links] for a bounded time, the link the
 * foreground holds if it does, and returns once what came is committed. Accounts in an unsupported
 * format are left untouched. While it runs, the [watchdog] counts it as a sync of the
 * account, as it does the sync of any other account; [failures] has how it ended before that ends.
 */
class SyncByNativeAccountTokenImpl(
    db: VaultDatabaseManager,
    crypto: NativeAccountCrypto,
    private val clock: Clock,
    private val blobs: NativeBlobStore,
    private val links: NativeLinkExchange? = null,
    private val watchdog: Watchdog? = null,
    private val status: NativeSyncStatus? = null,
    private val failures: NativeSyncFailures = NativeSyncFailures(),
    private val logRepository: LogRepository? = null,
    private val session: CoroutineContext = EmptyCoroutineContext,
    snapshots: NativeStatementSnapshots? = null,
) : SyncByNativeAccountToken {
    private val upgrade = NativeModelUpgrade(db, crypto, clock, session, snapshots)

    override fun invoke(token: NativeAccountToken): IO<Unit> {
        val io = sync(token)
        return watchdog?.track(AccountId(token.id), AccountTask.SYNC, io) ?: io
    }

    @Suppress("TooGenericExceptionCaught") // Whatever the run threw, the sync failed.
    private fun sync(token: NativeAccountToken): IO<Unit> = ioEffect {
        if (!token.hasSupportedFormat) {
            record(token, SyncFailureCause.VAULT_FORMAT)
            return@ioEffect
        }
        try {
            run(token)
        } catch (e: Throwable) {
            record(token, SyncFailureCause.SYNC, e)
            throw e
        }
        record(token, cause = null)
    }

    private suspend fun run(token: NativeAccountToken) {
        upgrade.run(token)
        // After the pass that erases, under the same rules: a blob no payload the device
        // holds lists goes, and what a sealing left that no running operation owns.
        blobs.sweep(token.id)
        // The meta row describes the local pass. A run that met nobody is a normal
        // outcome, but must not be presented as a completed exchange.
        val result = links?.exchangeResult(token.id) ?: return
        status?.record(token.id, result)
    }

    /**
     * Keeps why the sync of the account of [token] failed; a null [cause] is a sync that ended
     * well. Once the caller was cancelled or the vault locked, how the sync ended says nothing
     * of the account. A cancellation while neither happened, as a library throws one, is a
     * failure like any other.
     */
    private suspend fun record(
        token: NativeAccountToken,
        cause: SyncFailureCause?,
        error: Throwable? = null,
    ) {
        if (!currentCoroutineContext().isActive || !session.isActive) return
        val failure = cause?.let {
            BitwardenMeta.LastSyncResult.Failure(
                timestamp = clock.now(),
                causeCode = it.code,
            )
        }
        failures.recordRun(token.id, failure)
        if (error != null) logRepository?.postFailure(TAG, "Failed to sync a native account", error)
    }

    private companion object {
        const val TAG = "SyncNative"
    }
}
