package com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

/**
 * The devices of this device's person in the native account [accountId], by its local id: how
 * this device reaches each, adding the account to another device, and removing one. The route has
 * no descriptor, as [com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountPairRoute].
 */
data class NativeAccountDevicesRoute(val accountId: String) : Route {
    @Composable
    override fun Content() {
        NativeAccountDevicesScreen(
            accountId = accountId,
        )
    }
}
