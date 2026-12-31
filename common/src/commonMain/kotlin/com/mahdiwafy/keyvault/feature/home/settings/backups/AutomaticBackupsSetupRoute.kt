package com.mahdiwafy.keyvault.feature.home.settings.backups

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object AutomaticBackupsSetupRoute : Route {
    @Composable
    override fun Content() {
        AutomaticBackupsSetupScreen()
    }
}
