package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.vault.folders.FoldersRoute
import com.mahdiwafy.keyvault.feature.home.vault.folders.FoldersRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.vault.folders.WearFoldersRoute

object FoldersRouteFactoryWear : FoldersRouteFactory {
    override fun create(args: FoldersRoute.Args): Route {
        return WearFoldersRoute(args = args)
    }
}
