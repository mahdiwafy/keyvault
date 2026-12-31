package com.mahdiwafy.keyvault.feature.home.vault

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultListRoute
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationNodeVisualStack
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent

@Composable
fun VaultScreen(
    args: VaultRoute.Args,
) {
    val initialRoute = remember(args) {
        VaultListRoute(
            args = args,
        )
    }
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
            id = "vault",
            initial = initialRoute,
            persist = false,
        ) { backStack ->
            TwoPaneNavigationContent(backStack)
        }
    }
}
