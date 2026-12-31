package com.mahdiwafy.keyvault.wear.feature.privilegedapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearPrivilegedAppListRoute : Route {
    @Composable
    override fun Content() {
        WearPrivilegedAppListScreen()
    }
}
