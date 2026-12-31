package com.mahdiwafy.keyvault.wear.feature.team

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearAboutTeamRoute : Route {
    @Composable
    override fun Content() {
        WearAboutTeamScreen()
    }
}
