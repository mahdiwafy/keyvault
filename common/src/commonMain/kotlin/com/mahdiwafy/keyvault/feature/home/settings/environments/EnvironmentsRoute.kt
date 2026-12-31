package com.mahdiwafy.keyvault.feature.home.settings.environments

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

object EnvironmentsRoute : Route {
    override val descriptor get() = RouteDescriptor.Environments

    @Composable
    override fun Content() {
        EnvironmentsSettingsScreen()
    }
}
