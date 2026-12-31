package com.mahdiwafy.keyvault.feature.onboarding

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object OnboardingRoute : Route {
    @Composable
    override fun Content() {
        OnboardingScreen()
    }
}
