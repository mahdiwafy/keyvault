package com.mahdiwafy.keyvault.wear.feature.vault

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.vault.VaultRoute
import com.mahdiwafy.keyvault.feature.navigation.Route

data class WearVaultListRoute(
    val args: VaultRoute.Args = VaultRoute.Args(),
) : Route {
    @Composable
    override fun Content() {
        WearVaultListScreen(
            args = args,
        )
    }
}
