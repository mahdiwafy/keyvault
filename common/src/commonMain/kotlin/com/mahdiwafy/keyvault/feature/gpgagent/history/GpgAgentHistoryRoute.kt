package com.mahdiwafy.keyvault.feature.gpgagent.history

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

data class GpgAgentHistoryRoute(
    val cipherId: String? = null,
) : Route {
    @Composable
    override fun Content() {
        GpgAgentHistoryScreen(
            cipherId = cipherId,
        )
    }
}
