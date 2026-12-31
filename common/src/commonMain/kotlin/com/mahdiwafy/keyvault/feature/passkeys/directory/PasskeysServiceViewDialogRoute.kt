package com.mahdiwafy.keyvault.feature.passkeys.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.passkey.PassKeyServiceInfo
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

data class PasskeysServiceViewDialogRoute(
    val args: Args,
) : DialogRoute {
    data class Args(
        val model: PassKeyServiceInfo,
    )

    @Composable
    override fun Content() {
        PasskeysViewDialogScreen(
            args = args,
        )
    }
}
