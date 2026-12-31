package com.mahdiwafy.keyvault.provider.nativeaccount.blob

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAttachmentDownloads
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.NativeAccountCrypto
import com.mahdiwafy.keyvault.feature.nativeaccount.codec.Primitives
import com.mahdiwafy.keyvault.provider.nativeaccount.nativeAccountToken
import com.mahdiwafy.keyvault.provider.nativeaccount.store.NativeAccountStore
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSessions

/** This device's rule and the existing requests it affects change in one transaction. */
class NativeAttachmentDownloadSettings(
    private val db: VaultDatabaseManager,
    private val crypto: NativeAccountCrypto,
    private val sessions: NativeSessions,
) {
    private companion object {
        const val TAG = "NativeAttachmentDownloadSettings"
    }

    suspend fun set(
        accountId: String,
        rule: NativeAttachmentDownloads,
    ) = db.mutate(TAG) { database ->
        database.transaction {
            val token = database.nativeAccountToken(accountId) ?: return@transaction
            if (token.attachmentDownloads == rule) return@transaction
            val updated = token.copy(attachmentDownloads = rule)
            database.accountQueries.insert(accountId = accountId, data = updated)
            NativeAccountStore(database, updated, Primitives(crypto)).refreshBlobDownloads()
            afterCommit { sessions.wakeBlobs(accountId) }
        }
    }.bind()
}
