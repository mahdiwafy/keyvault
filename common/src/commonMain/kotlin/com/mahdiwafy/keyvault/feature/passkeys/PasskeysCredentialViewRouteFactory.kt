package com.mahdiwafy.keyvault.feature.passkeys

import com.mahdiwafy.keyvault.feature.navigation.Route

interface PasskeysCredentialViewRouteFactory {
    fun create(
        args: PasskeysCredentialViewRoute.Args,
    ): Route
}

object PasskeysCredentialViewRouteFactoryDefault : PasskeysCredentialViewRouteFactory {
    override fun create(
        args: PasskeysCredentialViewRoute.Args,
    ): Route {
        return PasskeysCredentialViewRoute(
            args = args,
        )
    }
}
