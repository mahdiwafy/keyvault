package com.mahdiwafy.keyvault.feature.gpgagent.tools.publickey

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.DialogRouteForResult
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope

data class GpgToolsPublicKeyRoute(
    val args: Args,
) : DialogRouteForResult<GpgToolsPublicKeyResult> {
    data class Args(
        val publicKey: String = "",
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<GpgToolsPublicKeyResult>,
    ) {
        GpgToolsPublicKeyScreen(
            args = args,
            transmitter = transmitter,
        )
    }
}

sealed interface GpgToolsPublicKeyResult {
    data object Deny : GpgToolsPublicKeyResult

    data class Confirm(
        val publicKeys: List<String>,
    ) : GpgToolsPublicKeyResult
}

inline fun RememberStateFlowScope.createGpgToolsPublicKeyDialogIntent(
    args: GpgToolsPublicKeyRoute.Args,
    noinline onConfirm: (List<String>) -> Unit,
): NavigationIntent {
    val route = registerRouteResultReceiver(
        route = GpgToolsPublicKeyRoute(
            args = args,
        ),
    ) { result ->
        if (result is GpgToolsPublicKeyResult.Confirm) {
            onConfirm(result.publicKeys)
        }
    }
    return NavigationIntent.NavigateToRoute(route)
}
