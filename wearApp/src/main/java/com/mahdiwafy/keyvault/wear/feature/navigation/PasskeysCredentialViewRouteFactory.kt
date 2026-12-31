package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.passkeys.PasskeysCredentialViewRoute
import com.mahdiwafy.keyvault.feature.passkeys.PasskeysCredentialViewRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.passkeys.WearPasskeysCredentialViewRoute

object PasskeysCredentialViewRouteFactoryWear : PasskeysCredentialViewRouteFactory {
    override fun create(
        args: PasskeysCredentialViewRoute.Args,
    ): Route {
        return WearPasskeysCredentialViewRoute(
            args = args,
        )
    }
}
