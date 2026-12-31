package com.mahdiwafy.keyvault.feature.auth.keepass

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

data object KeePassLoginRoute : RouteForResult<Unit> {
    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<Unit>,
    ) {
        KeePassLoginScreen(
            transmitter = transmitter,
        )
    }
}
