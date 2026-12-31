package com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices

import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import org.jetbrains.compose.resources.StringResource

internal sealed interface NativeDeviceDetailsState {
    data object Loading : NativeDeviceDetailsState
    data object Unavailable : NativeDeviceDetailsState

    class Failed(val retry: () -> Unit) : NativeDeviceDetailsState

    class Content(
        val name: String,
        val platform: String,
        val subtitle: String,
        val status: String?,
        val health: KeyVaultDevicesState.Health,
        val id: String,
        val copyId: () -> Unit,
        val history: List<Row>,
        val compatibility: List<Row>,
    ) : NativeDeviceDetailsState

    data class Row(
        val title: StringResource,
        val value: String,
        val count: String? = null,
    )
}
