package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.vault.VaultRoute
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.vault.WearVaultListRoute

object VaultRouteFactoryWear : VaultRouteFactory {
    override fun create(args: VaultRoute.Args): Route {
        return WearVaultListRoute(args = args)
    }
}
