package com.mahdiwafy.keyvault.feature.home.settings.permissions

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object PermissionsSettingsRouteImpl : Route {
    @Composable
    override fun Content() {
        PermissionsSettingsScreen()
    }
}
