package com.mahdiwafy.keyvault.feature.auth.bitwarden

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv

data class BitwardenLoginRoute(
    val args: Args = Args(),
) : RouteForResult<Unit> {
    data class Args(
        val accountId: String? = null,
        // common
        val clientSecret: String? = null,
        val clientSecretEditable: Boolean = true,
        val email: String? = null,
        val emailEditable: Boolean = true,
        val password: String? = null,
        val passwordEditable: Boolean = true,
        // server
        val env: ServerEnv = ServerEnv(),
        val envEditable: Boolean = true,
        /** Submit once automatically (first-run sign-in already entered). */
        val autoSubmit: Boolean = false,
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<Unit>,
    ) {
        BitwardenLoginScreen(
            transmitter = transmitter,
            args = args,
        )
    }
}