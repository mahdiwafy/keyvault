package com.mahdiwafy.keyvault.feature.confirmation.folder

import com.mahdiwafy.keyvault.feature.confirmation.organization.FolderInfo

sealed interface FolderConfirmationResult {
    data object Deny : FolderConfirmationResult

    data class Confirm(
        val folderInfo: FolderInfo,
    ) : FolderConfirmationResult
}
