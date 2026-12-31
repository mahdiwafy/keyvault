package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.license.LicenseRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.license.WearLicenseRoute

object LicenseRouteFactoryWear : LicenseRouteFactory {
    override fun create(): Route {
        return WearLicenseRoute
    }
}
