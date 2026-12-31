package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.usecase.RemoveFolderById
import com.mahdiwafy.keyvault.common.usecase.TrashCipherByFolderId
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolder
import com.mahdiwafy.keyvault.core.store.bitwarden.deleted
import com.mahdiwafy.keyvault.core.store.bitwarden.service
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.FolderParts
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyFolderById

/**
 * @author Wafy
 */
class RemoveFolderByIdImpl(
    private val modifyFolderById: ModifyFolderById,
    private val trashCipherByFolderId: TrashCipherByFolderId,
) : RemoveFolderById {
    companion object {
        private const val TAG = "RemoveFolderById.bitwarden"
    }

    override fun invoke(
        folderIds: Set<String>,
        onCiphersConflict: RemoveFolderById.OnCiphersConflict,
    ): IO<Unit> = withReads(
        folderIds = folderIds,
        onCiphersConflict = onCiphersConflict,
        reads = emptyMap(),
    )

    // The screen showed the folders: it gives the revisions it read.
    override fun withReads(
        folderIds: Set<String>,
        onCiphersConflict: RemoveFolderById.OnCiphersConflict,
        reads: Map<String, Long>,
    ): IO<Unit> = performRemoveFolder(
        folderIds = folderIds,
        onCiphersConflict = onCiphersConflict,
        reads = reads,
    ).flatMap { result ->
        // A folder of a native account was deleted with what is in it
        // in one save: its items are not trashed again.
        val otherFolderIds = folderIds - result.native
        when (onCiphersConflict) {
            RemoveFolderById.OnCiphersConflict.TRASH -> if (result.native.isEmpty() || otherFolderIds.isNotEmpty()) {
                performTrashCiphersByFolderId(otherFolderIds)
            } else {
                ioUnit()
            }

            RemoveFolderById.OnCiphersConflict.IGNORE -> ioUnit()
        }
    }

    private fun performRemoveFolder(
        folderIds: Set<String>,
        onCiphersConflict: RemoveFolderById.OnCiphersConflict,
        reads: Map<String, Long>,
    ) = modifyFolderById(
        folderIds,
        parts = FolderParts.Delete(
            withItems = onCiphersConflict == RemoveFolderById.OnCiphersConflict.TRASH,
        ),
        reads = reads,
    ) { model ->
        var new = model
        new = new.copy(
            data_ = BitwardenFolder.service.deleted.set(new.data_, true),
        )
        new
    }

    private fun performTrashCiphersByFolderId(
        folderIds: Set<String>,
    ) = trashCipherByFolderId(folderIds)
}
