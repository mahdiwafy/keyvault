package com.mahdiwafy.keyvault.feature.home.settings.autofill

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object AutofillSettingsRouteImpl : Route {
    @Composable
    override fun Content() {
        AutofillSettingsScreen()
    }
}
