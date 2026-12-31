package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.changepassword.ChangePasswordRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.changepassword.WearChangePasswordRoute

object ChangePasswordRouteFactoryWear : ChangePasswordRouteFactory {
    override fun create(): Route {
        return WearChangePasswordRoute
    }
}
