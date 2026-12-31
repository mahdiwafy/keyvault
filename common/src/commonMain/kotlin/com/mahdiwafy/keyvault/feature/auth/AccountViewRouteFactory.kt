package com.mahdiwafy.keyvault.feature.auth

import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route

interface AccountViewRouteFactory {
    fun create(
        accountId: AccountId,
    ): Route
}

object AccountViewRouteFactoryDefault : AccountViewRouteFactory {
    override fun create(
        accountId: AccountId,
    ): Route {
        return AccountViewRoute(
            accountId = accountId,
        )
    }
}
