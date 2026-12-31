package com.mahdiwafy.keyvault.feature.auth.certificate

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class AccountClientCertificateRoute(val accountId: String) : Route {
    override val descriptor get() = RouteDescriptor.AccountClientCertificate(accountId)

    @Composable
    override fun Content() = AccountClientCertificateScreen(accountId)
}
