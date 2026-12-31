package com.mahdiwafy.keyvault.wear.feature.send.view

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

data class WearSendViewRoute(
    val sendId: String,
    val accountId: String,
) : Route {
    @Composable
    override fun Content() {
        WearSendViewScreen(
            sendId = sendId,
            accountId = accountId,
        )
    }
}
