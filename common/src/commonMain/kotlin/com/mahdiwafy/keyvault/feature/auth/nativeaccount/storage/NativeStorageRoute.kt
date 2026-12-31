package com.mahdiwafy.keyvault.feature.auth.nativeaccount.storage

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

data class NativeStorageRoute(val accountId: String) : Route {
    @Composable
    override fun Content() {
        NativeStorageScreen(accountId)
    }
}
