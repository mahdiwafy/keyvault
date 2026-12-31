package com.mahdiwafy.keyvault.feature.keyvaultsync.devices

import com.mahdiwafy.keyvault.common.usecase.GetKeyVaultDevices
import com.mahdiwafy.keyvault.common.usecase.GetKeyVaultSyncStatus
import com.mahdiwafy.keyvault.common.usecase.LeaveKeyVaultGroup
import com.mahdiwafy.keyvault.common.usecase.RevokeKeyVaultDevice
import org.koin.core.scope.Scope

/** The use cases the devices screen reads and changes the sync group with. */
data class KeyVaultDevicesUseCases(
    val getKeyVaultDevices: GetKeyVaultDevices,
    val getKeyVaultSyncStatus: GetKeyVaultSyncStatus,
    val revokeKeyVaultDevice: RevokeKeyVaultDevice,
    val leaveKeyVaultGroup: LeaveKeyVaultGroup,
)

/** Returns the use cases of the devices screen from this vault session scope. */
fun Scope.keyvaultDevicesUseCases() = KeyVaultDevicesUseCases(
    getKeyVaultDevices = get(),
    getKeyVaultSyncStatus = get(),
    revokeKeyVaultDevice = get(),
    leaveKeyVaultGroup = get(),
)
