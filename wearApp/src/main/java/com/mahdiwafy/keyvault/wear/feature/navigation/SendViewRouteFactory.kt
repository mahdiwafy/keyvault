package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.send.view.SendViewRouteFactory
import com.mahdiwafy.keyvault.wear.feature.send.view.WearSendViewRoute

object SendViewRouteFactoryWear : SendViewRouteFactory {
    override fun create(
        sendId: String,
        accountId: String,
    ) = WearSendViewRoute(
            sendId = sendId,
            accountId = accountId,
        )
}
