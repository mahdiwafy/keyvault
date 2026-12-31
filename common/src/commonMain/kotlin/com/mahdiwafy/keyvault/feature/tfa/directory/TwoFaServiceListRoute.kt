package com.mahdiwafy.keyvault.feature.tfa.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object TwoFaServiceListRoute : Route {
    @Composable
    override fun Content() {
        TwoFaServiceListScreen()
    }
}
