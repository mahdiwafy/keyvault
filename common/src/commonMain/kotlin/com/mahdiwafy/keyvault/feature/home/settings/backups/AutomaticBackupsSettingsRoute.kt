package com.mahdiwafy.keyvault.feature.home.settings.backups

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object AutomaticBackupsSettingsRoute : Route {
    @Composable
    override fun Content() {
        AutomaticBackupsSettingsScreen()
    }
}
