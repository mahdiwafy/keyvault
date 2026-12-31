package com.mahdiwafy.keyvault.feature.home.settings.security

import com.mahdiwafy.keyvault.feature.navigation.Route

interface SecuritySettingsRouteFactory {
    fun create(): Route
}

object SecuritySettingsRouteFactoryDefault : SecuritySettingsRouteFactory {
    override fun create(): Route {
        return SecuritySettingsRouteImpl
    }
}
