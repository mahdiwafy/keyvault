package com.mahdiwafy.keyvault.feature.license

import com.mahdiwafy.keyvault.feature.navigation.Route

interface LicenseRouteFactory {
    fun create(): Route
}

object LicenseRouteFactoryDefault : LicenseRouteFactory {
    override fun create(): Route {
        return LicenseRouteImpl
    }
}
