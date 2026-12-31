package com.mahdiwafy.keyvault.feature.home.settings.autofill

import com.mahdiwafy.keyvault.feature.navigation.Route

interface AutofillSettingsRouteFactory {
    fun create(): Route
}

object AutofillSettingsRouteFactoryDefault : AutofillSettingsRouteFactory {
    override fun create(): Route {
        return AutofillSettingsRouteImpl
    }
}
