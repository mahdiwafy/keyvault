package com.mahdiwafy.keyvault.feature.home.vault.screen

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class VaultViewPasswordHistoryRoute(
    val itemId: String,
) : Route {
    override val descriptor get() = RouteDescriptor.PasswordHistory(itemId)

    @Composable
    override fun Content() {
        VaultViewPasswordHistoryScreen(
            itemId = itemId,
        )
    }
}
