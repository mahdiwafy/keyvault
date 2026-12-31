package com.mahdiwafy.keyvault.feature.passkeys

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

data class PasskeysCredentialViewRoute(
    val args: Args,
) : DialogRoute {
    data class Args(
        val cipherId: String,
        val credentialId: String,
        val model: DSecret.Login.Fido2Credentials,
    )

    @Composable
    override fun Content() {
        PasskeysCredentialViewScreen(
            args = args,
        )
    }
}
