package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.settings.display.UiSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.settings.ui.WearSettingsUiRoute

object UiSettingsRouteFactoryWear : UiSettingsRouteFactory {
    override fun create(): Route {
        return WearSettingsUiRoute
    }
}
