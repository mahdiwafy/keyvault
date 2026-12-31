package com.mahdiwafy.keyvault.feature.justdeleteme.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent
import com.mahdiwafy.keyvault.ui.screenMaxWidthCompact

@Composable
fun JustDeleteMeServicesScreen() {
    NavigationRouter(
        id = JustDeleteMeServicesRoute.ROUTER_NAME,
        initial = JustDeleteMeServiceListRoute,
    ) { backStack ->
        TwoPaneNavigationContent(
            backStack,
            detailPaneMaxWidth = screenMaxWidthCompact,
        )
    }
}
