package com.mahdiwafy.keyvault.wear.feature.auth.bitwarden.twofactor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRoute
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.provider.bitwarden.model.TwoFactorProviderArgument

@Stable
data class WearBitwardenLoginTwofaProviderRoute(
    val args: BitwardenLoginTwofaRoute.Args,
    val provider: TwoFactorProviderArgument,
) : RouteForResult<Unit> {
    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<Unit>,
    ) {
        WearBitwardenLoginTwofaProviderScreen(
            args = args,
            provider = provider,
            transmitter = transmitter,
        )
    }
}
