package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.wear.feature.confirmation.WearConfirmationRoute

object ConfirmationRouteFactoryWear : ConfirmationRouteFactory {
    override fun create(
        args: ConfirmationRoute.Args,
    ): RouteForResult<ConfirmationResult> {
        return WearConfirmationRoute(args = args)
    }
}
