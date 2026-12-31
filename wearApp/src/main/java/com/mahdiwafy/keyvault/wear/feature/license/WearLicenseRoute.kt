package com.mahdiwafy.keyvault.wear.feature.license

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearLicenseRoute : Route {
    @Composable
    override fun Content() {
        WearLicenseScreen()
    }
}
