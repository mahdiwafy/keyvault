package com.mahdiwafy.keyvault.feature.equivalentdomains

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class EquivalentDomainsRoute(
    val args: Args,
) : Route {
    data class Args(
        val accountId: AccountId,
    )

    override val descriptor get() = RouteDescriptor.EquivalentDomains(args.accountId.id)

    @Composable
    override fun Content() {
        EquivalentDomainsScreen(
            args = args,
        )
    }
}
