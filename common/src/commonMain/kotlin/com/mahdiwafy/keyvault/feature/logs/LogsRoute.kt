package com.mahdiwafy.keyvault.feature.logs

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object LogsRoute : Route {
    @Composable
    override fun Content() {
        LogsScreen()
    }
}
