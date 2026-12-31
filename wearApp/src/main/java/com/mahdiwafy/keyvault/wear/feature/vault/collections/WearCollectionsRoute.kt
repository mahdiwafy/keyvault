package com.mahdiwafy.keyvault.wear.feature.vault.collections

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRoute
import com.mahdiwafy.keyvault.feature.navigation.Route

data class WearCollectionsRoute(
    val args: CollectionsRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        WearCollectionsScreen(
            args = args,
        )
    }
}
