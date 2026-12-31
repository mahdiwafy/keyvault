package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.privilegedapp.PrivilegedAppListRouteFactory
import com.mahdiwafy.keyvault.wear.feature.privilegedapp.WearPrivilegedAppListRoute

object PrivilegedAppListRouteFactoryWear : PrivilegedAppListRouteFactory {
    override fun create(): Route {
        return WearPrivilegedAppListRoute
    }
}
