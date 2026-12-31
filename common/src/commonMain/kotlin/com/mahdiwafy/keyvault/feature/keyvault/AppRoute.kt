package com.mahdiwafy.keyvault.feature.keyvault

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object AppRoute : Route {
    @Composable
    override fun Content() {
        AppScreen()
    }
}
