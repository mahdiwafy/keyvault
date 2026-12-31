package com.mahdiwafy.keyvault.feature.onboarding

import com.mahdiwafy.keyvault.feature.navigation.Route

interface OnboardingRouteFactory {
    fun create(): Route
}

object OnboardingRouteFactoryDefault : OnboardingRouteFactory {
    override fun create(): Route {
        return OnboardingRoute
    }
}
