package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.TrashCipherByFolderId
import com.mahdiwafy.keyvault.common.usecase.TrashCipherById

/**
 * @author Wafy
 */
class TrashCipherByFolderIdImpl(
    private val getCiphers: GetCiphers,
    private val trashCipherById: TrashCipherById,
) : TrashCipherByFolderId {
    companion object {
        private const val TAG = "TrashCipherByFolderId.bitwarden"
    }

    override fun invoke(
        folderIds: Set<String?>,
    ): IO<Unit> = performTrashCipherByFolderId(
        folderIds = folderIds,
    ).map { Unit }

    private fun performTrashCipherByFolderId(
        folderIds: Set<String?>,
    ) = getCiphers()
        .toIO()
        .effectMap { ciphers ->
            ciphers
                .asSequence()
                .filter { it.folderId in folderIds }
                .map { it.id }
                .toSet()
        }
        .flatMap { cipherIds ->
            trashCipherById(cipherIds)
        }
}
