package com.mahdiwafy.keyvault.feature.home.vault.organizations

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class OrganizationsRoute(
    val args: Args,
) : Route {
    data class Args(
        val accountId: AccountId,
    )

    override val descriptor get() = RouteDescriptor.Organizations(args.accountId.id)

    @Composable
    override fun Content() {
        OrganizationsScreen(
            args = args,
        )
    }
}
