package com.mahdiwafy.keyvault.feature.auth.nativeaccount.collections

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

/**
 * Every collection this device's person can read in the shareable native account [accountId], by
 * its local id. The route has no descriptor, as
 * [com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices.NativeAccountDevicesRoute].
 */
data class NativeCollectionsRoute(val accountId: String) : Route {
    @Composable
    override fun Content() {
        NativeCollectionsScreen(
            accountId = accountId,
        )
    }
}
