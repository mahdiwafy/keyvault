package com.mahdiwafy.keyvault.feature.auth.nativeaccount.activity

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

data class NativeActivityRoute(val accountId: String) : Route {
    @Composable
    override fun Content() {
        NativeActivityScreen(
            accountId = accountId,
        )
    }
}
