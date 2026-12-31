package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.usecase.AddFolder
import com.mahdiwafy.keyvault.common.usecase.AddFolderRequest
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolder
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenService
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyDatabase
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeAccountSave
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeChange
import com.mahdiwafy.keyvault.provider.nativeaccount.save.NativeSave
import com.mahdiwafy.keyvault.provider.nativeaccount.save.nativeAccountIds
import com.mahdiwafy.keyvault.provider.nativeaccount.save.requireSaved
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * @author Wafy
 */
class AddFolderImpl(
    private val modifyDatabase: ModifyDatabase,
    private val cryptoGenerator: CryptoGenerator,
    private val nativeSave: NativeAccountSave,
) : AddFolder {
    companion object {
        private const val TAG = "AddFolder.bitwarden"
    }

    override fun invoke(
        requests: Collection<AddFolderRequest>,
    ): IO<List<String>> = modifyDatabase { database ->
        val dao = database.folderQueries
        val now = Clock.System.now()

        val models = requests.map { it.toFolder(cryptoGenerator.uuid(), now) }
        if (models.isEmpty()) {
            return@modifyDatabase ModifyDatabase.Result(
                changedAccountIds = emptySet(),
                value = emptyList(),
            )
        }
        // A folder of a native account is made by its account's save, as
        // an item of the person's private part.
        val nativeAccountIds = database.nativeAccountIds(models.map { it.accountId })
        dao.transaction {
            models.forEach { folder ->
                if (folder.accountId in nativeAccountIds) return@forEach
                dao.insert(
                    folderId = folder.folderId,
                    accountId = folder.accountId,
                    data = folder,
                )
            }
            models
                .filter { it.accountId in nativeAccountIds }
                .groupBy { it.accountId }
                .forEach { (accountId, folders) ->
                    val save = NativeSave(folders.map(NativeChange::NewFolder))
                    nativeSave.inTransaction(database, accountId, save).requireSaved()
                }
        }

        val changedAccountIds = models
            .map { AccountId(it.accountId) }
            .toSet()
        ModifyDatabase.Result(
            changedAccountIds = changedAccountIds,
            // Follows the request order,
            // as the interface promises.
            value = models.map { it.folderId },
        )
    }
}

internal fun AddFolderRequest.toFolder(
    folderId: String,
    now: Instant,
) = BitwardenFolder(
    accountId = accountId.id,
    folderId = folderId,
    revisionDate = now,
    name = name,
    parentId = parentId,
    hierarchyMode = hierarchyMode,
    service = BitwardenService(version = BitwardenService.VERSION),
)
