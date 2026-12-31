package com.mahdiwafy.keyvault.feature.home.settings.other

import com.mahdiwafy.keyvault.feature.navigation.Route

interface OtherSettingsRouteFactory {
    fun create(): Route
}

object OtherSettingsRouteFactoryDefault : OtherSettingsRouteFactory {
    override fun create(): Route {
        return OtherSettingsRouteImpl
    }
}
