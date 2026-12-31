package com.mahdiwafy.keyvault.feature.home.settings.ssh

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object SshSettingsRoute : Route {
    @Composable
    override fun Content() {
        SshSettingsScreen()
    }
}
