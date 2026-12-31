package com.mahdiwafy.keyvault.feature.watchtower.alerts

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.DFilter
import com.mahdiwafy.keyvault.feature.navigation.Route

data class WatchtowerNewAlertsRoute(
    val args: WatchtowerAlertsRoute.Args = WatchtowerAlertsRoute.Args(),
) : Route {
    @Composable
    override fun Content() {
        WatchtowerNewAlerts(
            args = args,
        )
    }
}
