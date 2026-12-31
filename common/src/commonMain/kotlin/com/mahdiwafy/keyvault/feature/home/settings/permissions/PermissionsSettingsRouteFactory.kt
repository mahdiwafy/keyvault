package com.mahdiwafy.keyvault.feature.home.settings.permissions

import com.mahdiwafy.keyvault.feature.navigation.Route

interface PermissionsSettingsRouteFactory {
    fun create(): Route
}

object PermissionsSettingsRouteFactoryDefault : PermissionsSettingsRouteFactory {
    override fun create(): Route {
        return PermissionsSettingsRouteImpl
    }
}
