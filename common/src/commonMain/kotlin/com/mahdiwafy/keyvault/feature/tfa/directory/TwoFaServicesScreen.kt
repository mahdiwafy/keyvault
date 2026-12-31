package com.mahdiwafy.keyvault.feature.tfa.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent
import com.mahdiwafy.keyvault.ui.screenMaxWidthCompact

@Composable
fun TwoFaServicesScreen() {
    NavigationRouter(
        id = TwoFaServicesRoute.ROUTER_NAME,
        initial = TwoFaServiceListRoute,
    ) { backStack ->
        TwoPaneNavigationContent(
            backStack,
            detailPaneMaxWidth = screenMaxWidthCompact,
        )
    }
}
