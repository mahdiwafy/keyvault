package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.auth.AccountViewRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.wear.feature.account.WearAccountViewRoute

object AccountViewRouteFactoryWear : AccountViewRouteFactory {
    override fun create(
        accountId: AccountId,
    ): Route {
        return WearAccountViewRoute(
            accountId = accountId,
        )
    }
}
