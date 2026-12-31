package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.vault.VaultRoute
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.send.SendRoute
import com.mahdiwafy.keyvault.feature.send.SendRouteFactory
import com.mahdiwafy.keyvault.wear.feature.send.WearSendListRoute
import com.mahdiwafy.keyvault.wear.feature.vault.WearVaultListRoute

object SendListRouteFactoryWear : SendRouteFactory {
    override fun create(args: SendRoute.Args): Route {
        return WearSendListRoute(args = args)
    }
}
