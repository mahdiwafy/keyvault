package com.mahdiwafy.keyvault.feature.auth

import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AddAccountOption
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.route
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent

/** Provider logins report success. Native setup closes its own stack, including any pairing screen. */
internal fun addAccountAction(
    factory: BitwardenLoginRouteFactory,
    navigate: (NavigationIntent) -> Unit,
): (AddAccountOption) -> Unit = { option ->
    val route = option.route(factory) { navigate(NavigationIntent.Pop) }
    navigate(NavigationIntent.NavigateToRoute(route))
}
