package com.mahdiwafy.keyvault.wear.feature.vault.organizations

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsRoute
import com.mahdiwafy.keyvault.feature.navigation.Route

data class WearOrganizationsRoute(
    val args: OrganizationsRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        WearOrganizationsScreen(
            args = args,
        )
    }
}
