package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.settings.security.SecuritySettingsRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.settings.security.WearSettingsSecurityRoute

object SecuritySettingsRouteFactoryWear : SecuritySettingsRouteFactory {
    override fun create(): Route {
        return WearSettingsSecurityRoute
    }
}
