package com.mahdiwafy.keyvault.feature.changepassword

import com.mahdiwafy.keyvault.feature.navigation.Route

interface ChangePasswordRouteFactory {
    fun create(): Route
}

object ChangePasswordRouteFactoryDefault : ChangePasswordRouteFactory {
    override fun create(): Route {
        return ChangePasswordRoute
    }
}
