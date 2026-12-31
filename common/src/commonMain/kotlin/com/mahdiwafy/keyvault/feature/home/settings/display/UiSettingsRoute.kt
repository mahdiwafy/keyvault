package com.mahdiwafy.keyvault.feature.home.settings.display

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object UiSettingsRouteImpl : Route {
    @Composable
    override fun Content() {
        UiSettingsScreen()
    }
}
