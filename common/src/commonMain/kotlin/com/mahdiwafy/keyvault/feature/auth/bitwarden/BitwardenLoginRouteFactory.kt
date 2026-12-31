package com.mahdiwafy.keyvault.feature.auth.bitwarden

import com.mahdiwafy.keyvault.feature.navigation.RouteForResult

interface BitwardenLoginRouteFactory {
    fun create(
        args: BitwardenLoginRoute.Args = BitwardenLoginRoute.Args(),
    ): RouteForResult<Unit>
}

object BitwardenLoginRouteFactoryDefault : BitwardenLoginRouteFactory {
    override fun create(
        args: BitwardenLoginRoute.Args,
    ): RouteForResult<Unit> {
        return BitwardenLoginRoute(
            args = args,
        )
    }
}
