package com.mahdiwafy.keyvault.feature.home.vault.organization

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

data class OrganizationRoute(
    val args: Args,
) : DialogRoute {
    data class Args(
        val organizationId: String,
    )

    @Composable
    override fun Content() {
        OrganizationScreen(
            args = args,
        )
    }
}
