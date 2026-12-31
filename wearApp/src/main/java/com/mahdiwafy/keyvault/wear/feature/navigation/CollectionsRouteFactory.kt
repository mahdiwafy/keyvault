package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRoute
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.vault.collections.WearCollectionsRoute

object CollectionsRouteFactoryWear : CollectionsRouteFactory {
    override fun create(args: CollectionsRoute.Args): Route {
        return WearCollectionsRoute(args = args)
    }
}
