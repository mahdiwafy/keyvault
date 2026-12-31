package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatTap
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentReconciler
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadGarbageCollector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob

interface SyncByToken : (ServiceToken) -> IO<Unit>

class SyncByTokenImpl(
    private val syncByBitwardenToken: SyncByBitwardenToken,
    private val syncByKeePassToken: SyncByKeePassToken,
    private val syncByNativeAccountToken: SyncByNativeAccountToken,
    private val pendingUploadGarbageCollector: PendingUploadGarbageCollector,
    private val offlineAttachmentReconciler: OfflineAttachmentReconciler,
    syncScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : SyncByToken {
    private val scheduler = AccountSyncScheduler(
        scope = syncScope,
        sync = ::syncNow,
    )

    override fun invoke(token: ServiceToken): IO<Unit> = scheduler.enqueue(token)

    private fun syncNow(token: ServiceToken): IO<Unit> = when (token) {
        is BitwardenToken -> syncByBitwardenToken(token)
        is KeePassToken -> syncByKeePassToken(token)
        is NativeAccountToken -> syncByNativeAccountToken(token)
    }.flatTap {
        pendingUploadGarbageCollector(token.id)
    }.flatTap {
        // Never fails, and starts the fetches without waiting for them.
        offlineAttachmentReconciler.reconcile(
            accountId = token.id,
            resetAttempts = true,
        )
    }
}

interface SyncByBitwardenToken : (BitwardenToken) -> IO<Unit>

interface SyncByKeePassToken : (KeePassToken) -> IO<Unit>

interface SyncByNativeAccountToken : (NativeAccountToken) -> IO<Unit>
