package com.mahdiwafy.keyvault.feature.sshagent.history

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class SshAgentHistoryRoute(
    val cipherId: String? = null,
) : Route {
    override val descriptor get() = RouteDescriptor.SshAgentHistory(cipherId)

    @Composable
    override fun Content() {
        SshAgentHistoryScreen(
            cipherId = cipherId,
        )
    }
}
