package com.mahdiwafy.keyvault.feature.home.settings

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

object SettingsRoute : Route {
    const val ROUTER_NAME = "settings"

    override val descriptor get() = RouteDescriptor.Settings

    @Composable
    override fun Content() {
        SettingsScreen()
    }
}
