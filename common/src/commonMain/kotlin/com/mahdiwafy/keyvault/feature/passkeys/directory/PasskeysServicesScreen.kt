package com.mahdiwafy.keyvault.feature.passkeys.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent
import com.mahdiwafy.keyvault.ui.screenMaxWidthCompact

@Composable
fun PasskeysServicesScreen() {
    NavigationRouter(
        id = PasskeysServicesRoute.ROUTER_NAME,
        initial = PasskeysServiceListRoute,
    ) { backStack ->
        TwoPaneNavigationContent(
            backStack,
            detailPaneMaxWidth = screenMaxWidthCompact,
        )
    }
}
