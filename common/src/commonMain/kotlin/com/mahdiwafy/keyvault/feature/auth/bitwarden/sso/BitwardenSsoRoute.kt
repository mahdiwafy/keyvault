package com.mahdiwafy.keyvault.feature.auth.bitwarden.sso

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv

/** Signs in with SSO, then unlocks the vault with the master password or Key Connector. */
data class BitwardenSsoRoute(
    val args: Args,
) : RouteForResult<Unit> {
    data class Args(
        /** The account to log in again, or `null` to add a new one. */
        val accountId: String? = null,
        val env: ServerEnv,
        val email: String,
        val organizationIdentifier: String? = null,
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<Unit>,
    ) {
        BitwardenSsoScreen(
            args = args,
            transmitter = transmitter,
        )
    }
}
