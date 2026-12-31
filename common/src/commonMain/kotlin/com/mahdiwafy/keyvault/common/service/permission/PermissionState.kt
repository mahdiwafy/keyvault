package com.mahdiwafy.keyvault.common.service.permission

import com.mahdiwafy.keyvault.platform.LeContext

sealed interface PermissionState {
    data object Granted : PermissionState

    data class Declined(
        val permission: Permission,
        val ask: (LeContext) -> Unit,
        val openSettings: (LeContext) -> Unit,
    ) : PermissionState
}
