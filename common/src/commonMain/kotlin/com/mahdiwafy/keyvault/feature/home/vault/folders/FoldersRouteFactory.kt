package com.mahdiwafy.keyvault.feature.home.vault.folders

import com.mahdiwafy.keyvault.feature.navigation.Route

interface FoldersRouteFactory {
    fun create(
        args: FoldersRoute.Args,
    ): Route
}

object FoldersRouteFactoryDefault : FoldersRouteFactory {
    override fun create(
        args: FoldersRoute.Args,
    ): Route {
        return FoldersRoute(
            args = args,
        )
    }
}
