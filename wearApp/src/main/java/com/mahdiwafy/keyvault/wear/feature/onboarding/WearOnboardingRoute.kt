package com.mahdiwafy.keyvault.wear.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearOnboardingRoute : Route {
    @Composable
    override fun Content() {
        WearOnboardingScreen()
    }
}
