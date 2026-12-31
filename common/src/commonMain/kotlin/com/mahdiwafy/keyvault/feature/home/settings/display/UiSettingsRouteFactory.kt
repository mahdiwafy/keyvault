package com.mahdiwafy.keyvault.feature.home.settings.display

import com.mahdiwafy.keyvault.feature.navigation.Route

interface UiSettingsRouteFactory {
    fun create(): Route
}

object UiSettingsRouteFactoryDefault : UiSettingsRouteFactory {
    override fun create(): Route {
        return UiSettingsRouteImpl
    }
}
