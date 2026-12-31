package com.mahdiwafy.keyvault.feature.datasafety

import com.mahdiwafy.keyvault.feature.navigation.Route

interface DataSafetyRouteFactory {
    fun create(): Route
}

object DataSafetyRouteFactoryDefault : DataSafetyRouteFactory {
    override fun create(): Route {
        return DataSafetyRoute
    }
}
