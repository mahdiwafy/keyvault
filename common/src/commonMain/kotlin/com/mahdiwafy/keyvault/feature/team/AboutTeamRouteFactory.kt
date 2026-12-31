package com.mahdiwafy.keyvault.feature.team

import com.mahdiwafy.keyvault.feature.navigation.Route

interface AboutTeamRouteFactory {
    fun create(): Route
}

object AboutTeamRouteFactoryDefault : AboutTeamRouteFactory {
    override fun create(): Route {
        return AboutTeamRoute
    }
}
