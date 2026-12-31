package com.mahdiwafy.keyvault.feature.home.settings.security

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object SecuritySettingsRouteImpl : Route {
    @Composable
    override fun Content() {
        SecuritySettingsScreen()
    }
}
