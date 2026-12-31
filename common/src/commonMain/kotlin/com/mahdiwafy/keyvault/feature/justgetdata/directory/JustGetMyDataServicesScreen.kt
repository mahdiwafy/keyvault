package com.mahdiwafy.keyvault.feature.justgetdata.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent
import com.mahdiwafy.keyvault.ui.screenMaxWidthCompact

@Composable
fun JustGetMyDataServicesScreen() {
    NavigationRouter(
        id = JustGetMyDataServicesRoute.ROUTER_NAME,
        initial = JustGetMyDataListRoute,
    ) { backStack ->
        TwoPaneNavigationContent(
            backStack,
            detailPaneMaxWidth = screenMaxWidthCompact,
        )
    }
}
