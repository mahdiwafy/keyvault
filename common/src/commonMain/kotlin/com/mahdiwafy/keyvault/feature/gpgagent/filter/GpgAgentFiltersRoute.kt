package com.mahdiwafy.keyvault.feature.gpgagent.filter

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.agent.filter.KeyAgentFiltersScreen
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.protocol_gpg

object GpgAgentFiltersRoute : Route {
    @Composable
    override fun Content() {
        KeyAgentFiltersScreen(
            protocol = Res.string.protocol_gpg,
            state = produceGpgAgentFiltersState(),
        )
    }
}
