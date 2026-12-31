package com.mahdiwafy.keyvault.feature.send

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationNodeVisualStack
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.send.list.SendListRoute
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneNavigationContent

@Composable
fun SendScreen(
    args: SendRoute.Args,
) {
    val initialRoute = remember(args) {
        SendListRoute(args)
    }
    // Send screen actually does not add any depth to the
    // navigation stack, it just renders sub-windows.
    val visualStack = LocalNavigationNodeVisualStack.current
        .run {
            removeAt(lastIndex)
        }
    CompositionLocalProvider(
        LocalNavigationNodeVisualStack provides visualStack,
    ) {
        NavigationRouter(
            id = "send",
            initial = initialRoute,
            persist = false,
        ) { backStack ->
            TwoPaneNavigationContent(backStack)
        }
    }
}
