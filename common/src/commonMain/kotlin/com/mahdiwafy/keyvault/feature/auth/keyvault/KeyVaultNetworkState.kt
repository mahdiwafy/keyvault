package com.mahdiwafy.keyvault.feature.auth.keyvault

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.feature.auth.common.SwitchFieldModel
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel

/** How this device reaches the other devices. */
@Immutable
data class KeyVaultNetworkState(
    val relayUrl: TextFieldModel,
    val iceUrl: TextFieldModel,
    val accessToken: TextFieldModel,
    val allowLan: SwitchFieldModel,
    /** Lets the relay keep the state of the group for the devices that are offline. */
    val relayStorage: SwitchFieldModel,
)
