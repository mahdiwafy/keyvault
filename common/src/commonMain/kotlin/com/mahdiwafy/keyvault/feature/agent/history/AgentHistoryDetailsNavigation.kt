package com.mahdiwafy.keyvault.feature.agent.history

import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope

/** Opens the details dialog of one request of an agent request log. */
fun RememberStateFlowScope.navigateToAgentHistoryDetails(
    details: AgentHistoryDetails,
) {
    val route = AgentHistoryDetailsRoute(details)
    navigate(NavigationIntent.NavigateToRoute(route))
}
