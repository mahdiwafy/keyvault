package com.mahdiwafy.keyvault.feature.authrequest

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

/** The pending access requests of an account. */
data class AuthRequestsRoute(
    val accountId: AccountId,
) : Route {
    override val descriptor get() = RouteDescriptor.AuthRequests(
        accountId = accountId.id,
    )

    @Composable
    override fun Content() {
        AuthRequestsScreen(
            accountId = accountId,
        )
    }
}
