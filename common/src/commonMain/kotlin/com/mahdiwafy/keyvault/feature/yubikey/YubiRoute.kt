package com.mahdiwafy.keyvault.feature.yubikey

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object YubiRoute : Route {
    @Composable
    override fun Content() {
        YubiScreen()
    }
}
