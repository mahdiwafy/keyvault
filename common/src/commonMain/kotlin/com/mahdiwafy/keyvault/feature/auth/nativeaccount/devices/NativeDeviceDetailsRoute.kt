package com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.navigation.Route

data class NativeDeviceDetailsRoute(
    val accountId: String,
    val device: Id,
) : Route {
    @Composable
    override fun Content() {
        NativeDeviceDetailsScreen(accountId, device)
    }
}
