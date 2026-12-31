package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.onboarding.OnboardingRouteFactory
import com.mahdiwafy.keyvault.wear.feature.onboarding.WearOnboardingRoute

object OnboardingRouteFactoryWear : OnboardingRouteFactory {
    override fun create(): Route {
        return WearOnboardingRoute
    }
}
