package com.mahdiwafy.keyvault.feature.home.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationNodeVisualStack
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent
import com.mahdiwafy.keyvault.ui.screenMaxWidthCompact

@Composable
fun SettingsScreen(
    initial: Route = SettingListRoute,
) {
    // Vault screen actually does not add any depth to the
    // navigation stack, it just renders sub-windows.
    val visualStack = LocalNavigationNodeVisualStack.current
        .run {
            removeAt(lastIndex)
        }
    CompositionLocalProvider(
        LocalNavigationNodeVisualStack provides visualStack,
    ) {
        NavigationRouter(
            id = SettingsRoute.ROUTER_NAME,
            initial = initial,
            persist = false,
        ) { backStack ->
            TwoPaneNavigationContent(
                backStack,
                detailPaneMaxWidth = screenMaxWidthCompact,
            )
        }
    }
}
