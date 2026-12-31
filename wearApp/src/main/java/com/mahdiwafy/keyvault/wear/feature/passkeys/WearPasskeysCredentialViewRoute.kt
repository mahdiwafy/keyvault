package com.mahdiwafy.keyvault.wear.feature.passkeys

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.passkeys.PasskeysCredentialViewRoute

data class WearPasskeysCredentialViewRoute(
    val args: PasskeysCredentialViewRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        WearPasskeysCredentialViewScreen(
            args = args,
        )
    }
}
