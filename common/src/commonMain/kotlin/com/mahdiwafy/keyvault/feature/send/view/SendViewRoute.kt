package com.mahdiwafy.keyvault.feature.send.view

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class SendViewRoute(
    val sendId: String,
    val accountId: String,
) : Route {
    override val descriptor get() = RouteDescriptor.SendView(sendId, accountId)

    @Composable
    override fun Content() {
        SendViewScreen(
            sendId = sendId,
            accountId = accountId,
        )
    }
}
