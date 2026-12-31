package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.vault.view.WearVaultViewRoute

object VaultViewRouteFactoryWear : VaultViewRouteFactory {
    override fun create(
        itemId: String,
        accountId: String,
        tag: String?,
    ): Route {
        return WearVaultViewRoute(
            itemId = itemId,
            accountId = accountId,
        )
    }
}
