package com.mahdiwafy.keyvault.wear.feature.settings.other

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearSettingsOtherRoute : Route {
    @Composable
    override fun Content() {
        WearSettingsOtherScreen()
    }
}
