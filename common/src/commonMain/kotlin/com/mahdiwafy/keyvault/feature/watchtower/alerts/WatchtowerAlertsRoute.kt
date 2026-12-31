package com.mahdiwafy.keyvault.feature.watchtower.alerts

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.DFilter
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class WatchtowerAlertsRoute(
    val args: Args = Args(),
) : Route {
    companion object {
        const val ROUTER_NAME = "watchtower_alerts"
    }

    data class Args(
        val filter: DFilter? = null,
    )

    override val descriptor get() = RouteDescriptor.WatchtowerAlerts(filter = args.filter)

    @Composable
    override fun Content() {
        WatchtowerAlerts(
            args = args,
        )
    }
}
