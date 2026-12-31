package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.home.settings.autofill.AutofillSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.settings.autofill.WearSettingsAutofillRoute

object AutofillSettingsRouteFactoryWear : AutofillSettingsRouteFactory {
    override fun create(): Route {
        return WearSettingsAutofillRoute
    }
}
