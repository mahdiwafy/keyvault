package com.mahdiwafy.keyvault.feature.cliagent.history

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryClient
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

/**
 * The request log of the CLI agent: the requests of one [client], or
 * all the requests that reached one environment.
 */
data class CliAgentHistoryRoute(
    val client: CliAgentUsageHistoryClient? = null,
    val cipherId: String? = null,
) : Route {
    override val descriptor get() = RouteDescriptor.CliAgentHistory(client, cipherId)

    @Composable
    override fun Content() {
        CliAgentHistoryScreen(
            client = client,
            cipherId = cipherId,
        )
    }
}
