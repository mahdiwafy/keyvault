package com.mahdiwafy.keyvault.wear.feature.auth.bitwarden.twofactor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRoute
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

@Stable
data class WearBitwardenLoginTwofaRoute(
    val args: BitwardenLoginTwofaRoute.Args,
) : RouteForResult<Unit> {
    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<Unit>,
    ) {
        WearBitwardenLoginTwofaScreen(
            args = args,
            transmitter = transmitter,
        )
    }
}
