package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.FolderOwnership2
import com.mahdiwafy.keyvault.common.usecase.AddFolder
import com.mahdiwafy.keyvault.common.usecase.AddFolderRequest
import com.mahdiwafy.keyvault.common.usecase.MoveCipherToFolderById
import com.mahdiwafy.keyvault.common.usecase.ResolveFolderHierarchyMode
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.folderId
import com.mahdiwafy.keyvault.feature.confirmation.organization.FolderInfo
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyCipherById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.CipherParts

/**
 * @author Wafy
 */
class MoveCipherToFolderByIdImpl(
    private val modifyCipherById: ModifyCipherById,
    private val addFolder: AddFolder,
    private val resolveFolderHierarchyMode: ResolveFolderHierarchyMode,
) : MoveCipherToFolderById {
    companion object {
        private const val TAG = "MoveCipherToFolderById.bitwarden"
    }

    override fun invoke(
        cipherIds: Set<String>,
        ownership: FolderOwnership2,
    ): IO<Unit> = ioEffect {
        val folderId = when (val folder = ownership.folder) {
            is FolderInfo.None -> null
            is FolderInfo.New -> {
                val accountId = AccountId(ownership.accountId)
                val hierarchyMode = resolveFolderHierarchyMode(accountId)
                    .bind()
                val rq = listOf(
                    AddFolderRequest(
                        accountId = accountId,
                        name = folder.name,
                        hierarchyMode = hierarchyMode,
                    ),
                )
                val rs = addFolder(rq)
                    .bind()
                rs.first()
            }

            is FolderInfo.Id -> folder.id
        }
        performSetFolder(
            cipherIds = cipherIds,
            folderId = folderId,
        ).map { Unit }.bind()
    }

    private fun performSetFolder(
        cipherIds: Set<String>,
        folderId: String?,
    ) = modifyCipherById(
        cipherIds,
        parts = CipherParts.Of(CipherPart.FolderId),
    ) { model ->
        var new = model
        new = new.copy(
            data_ = BitwardenCipher.folderId.set(new.data_, folderId),
        )
        new
    }
}
