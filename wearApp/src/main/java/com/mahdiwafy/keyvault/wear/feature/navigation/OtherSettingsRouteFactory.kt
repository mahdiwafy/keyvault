package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.settings.other.OtherSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.settings.other.WearSettingsOtherRoute

object OtherSettingsRouteFactoryWear : OtherSettingsRouteFactory {
    override fun create(): Route {
        return WearSettingsOtherRoute
    }
}
