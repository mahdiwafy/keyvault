package com.mahdiwafy.keyvault.feature.authrequest

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

/** An access request of an account, to confirm or deny. */
data class AuthRequestRoute(
    val accountId: AccountId,
    val requestId: String,
) : Route {
    override val descriptor get() = RouteDescriptor.AuthRequest(
        accountId = accountId.id,
        requestId = requestId,
    )

    @Composable
    override fun Content() {
        AuthRequestScreen(
            accountId = accountId,
            requestId = requestId,
        )
    }
}
