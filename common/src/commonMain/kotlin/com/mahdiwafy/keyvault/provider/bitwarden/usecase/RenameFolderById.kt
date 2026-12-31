package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.usecase.RenameFolderById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolder
import com.mahdiwafy.keyvault.core.store.bitwarden.name
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.FolderPart
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.FolderParts
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyFolderById

/**
 * @author Wafy
 */
class RenameFolderByIdImpl(
    private val modifyFolderById: ModifyFolderById,
) : RenameFolderById {
    companion object {
        private const val TAG = "RenameFolderById.bitwarden"
    }

    override fun invoke(
        folderIdsToNames: Map<String, String>,
    ): IO<Unit> = performRenameFolder(
        folderIdsToNames = folderIdsToNames,
        reads = emptyMap(),
    )

    // The dialog showed the folders' names: it gives the revisions it read.
    override fun withReads(
        folderIdsToNames: Map<String, String>,
        reads: Map<String, Long>,
    ): IO<Unit> = performRenameFolder(
        folderIdsToNames = folderIdsToNames,
        reads = reads,
    )

    private fun performRenameFolder(
        folderIdsToNames: Map<String, String>,
        reads: Map<String, Long>,
    ) = modifyFolderById(
        folderIdsToNames
            .keys,
        parts = FolderParts.Of(setOf(FolderPart.Name)),
        reads = reads,
    ) { model ->
        val newName = folderIdsToNames.getValue(model.folderId)

        var new = model
        new = new.copy(
            data_ = BitwardenFolder.name.set(new.data_, newName),
        )
        new
    }.map { }
}
