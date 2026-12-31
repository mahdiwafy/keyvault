package com.mahdiwafy.keyvault.wear.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.settings.WearSettingsScreen

@Stable
object WearHomeRoute : Route {
    @Composable
    override fun Content() {
        WearHomeScreen()
    }
}
