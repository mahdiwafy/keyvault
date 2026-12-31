package com.mahdiwafy.keyvault.wear.feature.settings.security

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearSettingsSecurityRoute : Route {
    @Composable
    override fun Content() {
        WearSettingsSecurityScreen()
    }
}
