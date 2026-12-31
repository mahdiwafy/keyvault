package com.mahdiwafy.keyvault.common.model

import arrow.optics.optics
import com.mahdiwafy.keyvault.feature.confirmation.organization.FolderInfo

@optics
data class FolderOwnership2(
    val accountId: String,
    val folder: FolderInfo,
) {
    companion object;
}
