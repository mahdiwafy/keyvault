package com.mahdiwafy.keyvault.feature.send.view

import com.mahdiwafy.keyvault.feature.navigation.Route

interface SendViewRouteFactory {
    fun create(
        sendId: String,
        accountId: String,
    ): Route
}

object SendViewRouteFactoryDefault : SendViewRouteFactory {
    override fun create(
        sendId: String,
        accountId: String,
    ): Route {
        return SendViewRoute(
            sendId = sendId,
            accountId = accountId,
        )
    }
}
