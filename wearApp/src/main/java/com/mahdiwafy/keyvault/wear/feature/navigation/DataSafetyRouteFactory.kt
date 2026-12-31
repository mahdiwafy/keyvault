package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.datasafety.DataSafetyRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.datasafety.WearDataSafetyRoute

object DataSafetyRouteFactoryWear : DataSafetyRouteFactory {
    override fun create(): Route {
        return WearDataSafetyRoute
    }
}
