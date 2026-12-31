package com.mahdiwafy.keyvault.feature.passkeys.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

data class PasskeysServiceViewFullRoute(
    val args: PasskeysServiceViewDialogRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        PasskeysViewFullScreen(
            args = args,
        )
    }
}
