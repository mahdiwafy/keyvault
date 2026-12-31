package com.mahdiwafy.keyvault.wear.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearSettingsRoute : Route {
    @Composable
    override fun Content() {
        WearSettingsScreen()
    }
}
