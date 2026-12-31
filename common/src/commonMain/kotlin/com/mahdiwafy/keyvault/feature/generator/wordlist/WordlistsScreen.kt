package com.mahdiwafy.keyvault.feature.generator.wordlist

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.generator.wordlist.list.WordlistListRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent
import com.mahdiwafy.keyvault.ui.screenMaxWidthCompact

@Composable
fun WordlistsScreen() {
    NavigationRouter(
        id = WordlistsRoute.ROUTER_NAME,
        initial = WordlistListRoute,
    ) { backStack ->
        TwoPaneNavigationContent(
            backStack,
            detailPaneMaxWidth = screenMaxWidthCompact,
        )
    }
}
