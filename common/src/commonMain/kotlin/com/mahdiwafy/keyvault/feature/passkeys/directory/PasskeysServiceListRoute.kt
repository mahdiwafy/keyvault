package com.mahdiwafy.keyvault.feature.passkeys.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object PasskeysServiceListRoute : Route {
    @Composable
    override fun Content() {
        PasskeysListScreen()
    }
}
