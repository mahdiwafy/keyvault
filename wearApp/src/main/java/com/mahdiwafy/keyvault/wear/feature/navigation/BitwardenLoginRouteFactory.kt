package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRoute
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.wear.feature.auth.bitwarden.WearBitwardenLoginRoute

object BitwardenLoginRouteFactoryWear : BitwardenLoginRouteFactory {
    override fun create(
        args: BitwardenLoginRoute.Args,
    ): RouteForResult<Unit> {
        return WearBitwardenLoginRoute(
            args = args,
        )
    }
}
