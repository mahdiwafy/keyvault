package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsRoute
import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.vault.organizations.WearOrganizationsRoute

object OrganizationsRouteFactoryWear : OrganizationsRouteFactory {
    override fun create(args: OrganizationsRoute.Args): Route {
        return WearOrganizationsRoute(args = args)
    }
}
