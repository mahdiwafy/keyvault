package com.mahdiwafy.keyvault.feature.send.list

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.send.SendRoute

data class SendListRoute(
    val args: SendRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        SendListScreen(
            args = args,
        )
    }
}
