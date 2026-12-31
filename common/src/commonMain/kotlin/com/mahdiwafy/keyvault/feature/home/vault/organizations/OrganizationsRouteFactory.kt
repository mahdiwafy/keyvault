package com.mahdiwafy.keyvault.feature.home.vault.organizations

import com.mahdiwafy.keyvault.feature.navigation.Route

interface OrganizationsRouteFactory {
    fun create(
        args: OrganizationsRoute.Args,
    ): Route
}

object OrganizationsRouteFactoryDefault : OrganizationsRouteFactory {
    override fun create(
        args: OrganizationsRoute.Args,
    ): Route {
        return OrganizationsRoute(
            args = args,
        )
    }
}
