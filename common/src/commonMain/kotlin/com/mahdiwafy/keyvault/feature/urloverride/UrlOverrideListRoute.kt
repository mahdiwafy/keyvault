package com.mahdiwafy.keyvault.feature.urloverride

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object UrlOverrideListRoute : Route {
    @Composable
    override fun Content() {
        UrlOverrideListScreen()
    }
}
