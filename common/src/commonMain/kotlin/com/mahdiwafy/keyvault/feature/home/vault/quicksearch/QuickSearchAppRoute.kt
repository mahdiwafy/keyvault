package com.mahdiwafy.keyvault.feature.home.vault.quicksearch

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

data object QuickSearchAppRoute : Route {
    @Composable
    override fun Content() {
        QuickSearchAppScreen()
    }
}
