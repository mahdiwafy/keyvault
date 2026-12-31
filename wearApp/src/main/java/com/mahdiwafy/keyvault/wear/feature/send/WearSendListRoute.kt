package com.mahdiwafy.keyvault.wear.feature.send

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.send.SendRoute
import com.mahdiwafy.keyvault.wear.feature.send.WearSendListScreen

data class WearSendListRoute(
    val args: SendRoute.Args = SendRoute.Args(),
) : Route {
    @Composable
    override fun Content() {
        WearSendListScreen(
            args = args,
        )
    }
}
