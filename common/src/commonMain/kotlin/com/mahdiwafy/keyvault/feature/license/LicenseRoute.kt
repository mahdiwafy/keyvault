package com.mahdiwafy.keyvault.feature.license

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object LicenseRouteImpl : Route {
    @Composable
    override fun Content() {
        LicenseScreen()
    }
}
