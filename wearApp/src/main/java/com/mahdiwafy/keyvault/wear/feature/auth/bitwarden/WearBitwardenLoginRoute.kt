package com.mahdiwafy.keyvault.wear.feature.auth.bitwarden

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRoute
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.wear.feature.WearManualLoginScreen
import com.mahdiwafy.keyvault.wear.feature.auth.bitwarden.twofactor.WearBitwardenLoginTwofaRoute

@Stable
data class WearBitwardenLoginRoute(
    val args: BitwardenLoginRoute.Args = BitwardenLoginRoute.Args(),
) : RouteForResult<Unit> {
    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<Unit>,
    ) {
        val navigationController = LocalNavigationController.current
        WearManualLoginScreen(
            args = args,
            onSuccess = {
                transmitter(Unit)
            },
            onTwoFactor = { twoFactorArgs, onAuthenticated ->
                val route = registerRouteResultReceiver(
                    route = WearBitwardenLoginTwofaRoute(args = twoFactorArgs),
                ) {
                    onAuthenticated()
                    navigationController.queue(NavigationIntent.Pop)
                    transmitter(Unit)
                }
                navigationController.queue(NavigationIntent.NavigateToRoute(route))
            },
        )
    }
}
