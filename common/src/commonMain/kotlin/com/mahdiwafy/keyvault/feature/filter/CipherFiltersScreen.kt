package com.mahdiwafy.keyvault.feature.filter

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.filter.list.CipherFiltersListRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent
import com.mahdiwafy.keyvault.ui.screenMaxWidthCompact

@Composable
fun CipherFiltersScreen() {
    NavigationRouter(
        id = CipherFiltersRoute.ROUTER_NAME,
        initial = CipherFiltersListRoute,
    ) { backStack ->
        TwoPaneNavigationContent(
            backStack,
            detailPaneMaxWidth = screenMaxWidthCompact,
        )
    }
}
