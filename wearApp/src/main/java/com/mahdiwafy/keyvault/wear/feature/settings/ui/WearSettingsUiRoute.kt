package com.mahdiwafy.keyvault.wear.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearSettingsUiRoute : Route {
    @Composable
    override fun Content() {
        WearSettingsUiScreen()
    }
}
