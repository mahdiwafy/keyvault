package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRoute
import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.wear.feature.auth.bitwarden.twofactor.WearBitwardenLoginTwofaRoute

object BitwardenLoginTwofaRouteFactoryWear : BitwardenLoginTwofaRouteFactory {
    override fun create(
        args: BitwardenLoginTwofaRoute.Args,
    ): RouteForResult<Unit> {
        return WearBitwardenLoginTwofaRoute(
            args = args,
        )
    }
}
