package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.usecase.MergeFolderById
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyFolderById

/**
 * @author Wafy
 */
class MergeFolderByIdImpl(
    private val modifyFolderById: ModifyFolderById,
) : MergeFolderById {
    companion object {
        private const val TAG = "MergeFolderById.bitwarden"
    }

    override fun invoke(
        folderIds: Set<String>,
        folderName: String,
    ): IO<Unit> = ioUnit()
}
