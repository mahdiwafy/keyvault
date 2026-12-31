package com.mahdiwafy.keyvault.wear.feature.navigation

import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.team.AboutTeamRouteFactory
import com.mahdiwafy.keyvault.wear.feature.team.WearAboutTeamRoute

object AboutTeamRouteFactoryWear : AboutTeamRouteFactory {
    override fun create(): Route {
        return WearAboutTeamRoute
    }
}
