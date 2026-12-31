package com.mahdiwafy.keyvault.feature.applink.connection

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultNetworkFields
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultRelayScreen

/** The relay this device reaches its linked apps through; the same for every link. */
@Composable
fun AppLinkConnectionScreen() {
    val state = produceAppLinkConnectionScreenState()
    KeyVaultRelayScreen(
        loadableState = state,
        onSave = state.getOrNull()?.onSave,
    ) {
        KeyVaultNetworkFields(network = it.network)
    }
}
