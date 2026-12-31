package com.mahdiwafy.keyvault.feature.duplicates

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.feature.duplicates.list.DuplicatesListRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent
import com.mahdiwafy.keyvault.ui.screenMaxWidthCompact

@Composable
fun DuplicatesScreen(
    args: DuplicatesRoute.Args,
) {
    val initialRoute = remember(args) {
        DuplicatesListRoute(
            args = args,
        )
    }
    NavigationRouter(
        id = DuplicatesRoute.ROUTER_NAME,
        initial = initialRoute,
    ) { backStack ->
        TwoPaneNavigationContent(
            backStack,
            detailPaneMaxWidth = screenMaxWidthCompact,
        )
    }
}
