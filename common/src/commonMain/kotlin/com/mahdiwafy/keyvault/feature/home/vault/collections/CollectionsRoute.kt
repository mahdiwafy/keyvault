package com.mahdiwafy.keyvault.feature.home.vault.collections

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class CollectionsRoute(
    val args: Args,
) : Route {
    data class Args(
        val accountId: AccountId,
        val organizationId: String?,
    )

    override val descriptor get() = RouteDescriptor.Collections(args.accountId.id, args.organizationId)

    @Composable
    override fun Content() {
        CollectionsScreen(
            args = args,
        )
    }
}
