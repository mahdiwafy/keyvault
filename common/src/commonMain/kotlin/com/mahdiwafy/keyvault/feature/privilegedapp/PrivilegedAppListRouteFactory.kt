package com.mahdiwafy.keyvault.feature.privilegedapp

import com.mahdiwafy.keyvault.feature.navigation.Route

interface PrivilegedAppListRouteFactory {
    fun create(): Route
}

object PrivilegedAppListRouteFactoryDefault : PrivilegedAppListRouteFactory {
    override fun create(): Route {
        return PrivilegedAppListRoute
    }
}
