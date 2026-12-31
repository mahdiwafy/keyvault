package com.mahdiwafy.keyvault.feature.home.settings.gpg

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object GpgSettingsRoute : Route {
    @Composable
    override fun Content() {
        GpgSettingsScreen()
    }
}
