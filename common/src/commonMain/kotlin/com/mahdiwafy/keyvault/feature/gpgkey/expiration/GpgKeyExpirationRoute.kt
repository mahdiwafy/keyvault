package com.mahdiwafy.keyvault.feature.gpgkey.expiration

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyExpirationChange
import com.mahdiwafy.keyvault.common.service.crypto.GpgPublicKeyInfo
import com.mahdiwafy.keyvault.feature.navigation.DialogRouteForResult
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope

data class GpgKeyExpirationRoute(
    val args: Args,
) : DialogRouteForResult<GpgKeyExpirationChange> {
    data class Args(
        val keyInfo: GpgPublicKeyInfo,
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<GpgKeyExpirationChange>,
    ) {
        GpgKeyExpirationScreen(
            args = args,
            transmitter = transmitter,
        )
    }
}

fun RememberStateFlowScope.requestGpgKeyExpirationChange(
    keyInfo: GpgPublicKeyInfo,
    onConfirm: (GpgKeyExpirationChange) -> Unit,
) {
    val route = registerRouteResultReceiver(
        route = GpgKeyExpirationRoute(
            args = GpgKeyExpirationRoute.Args(
                keyInfo = keyInfo,
            ),
        ),
        block = onConfirm,
    )
    navigate(NavigationIntent.NavigateToRoute(route))
}
