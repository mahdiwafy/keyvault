package com.mahdiwafy.keyvault.wear.feature.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
data class WearAccountViewRoute(
    val accountId: AccountId,
) : Route {
    @Composable
    override fun Content() {
        AccountViewScreen(
            accountId = accountId,
        )
    }
}
