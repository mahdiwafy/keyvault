package com.mahdiwafy.keyvault.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.ui.theme.GlobalExpressive
import com.mahdiwafy.keyvault.ui.theme.LocalExpressive

data class AccountViewRoute(
    val accountId: AccountId,
) : Route {
    @Composable
    override fun Content() {
        AccountViewScreen(
            accountId = accountId,
        )
    }
}
