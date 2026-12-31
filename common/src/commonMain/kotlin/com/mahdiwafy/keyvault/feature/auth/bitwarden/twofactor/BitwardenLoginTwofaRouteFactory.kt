package com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor

import com.mahdiwafy.keyvault.feature.navigation.RouteForResult

interface BitwardenLoginTwofaRouteFactory {
    fun create(
        args: BitwardenLoginTwofaRoute.Args,
    ): RouteForResult<Unit>
}

object BitwardenLoginTwofaRouteFactoryDefault : BitwardenLoginTwofaRouteFactory {
    override fun create(
        args: BitwardenLoginTwofaRoute.Args,
    ): RouteForResult<Unit> {
        return BitwardenLoginTwofaRoute(
            args = args,
        )
    }
}
