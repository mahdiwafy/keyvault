package com.mahdiwafy.keyvault.wear.feature.settings.autofill

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearSettingsAutofillRoute : Route {
    @Composable
    override fun Content() {
        WearSettingsAutofillScreen()
    }
}
