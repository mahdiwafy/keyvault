package com.mahdiwafy.keyvault.feature.gpgagent.keyserver.search

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

object GpgKeyserverSearchRoute : Route {
    @Composable
    override fun Content() {
        GpgKeyserverSearchScreen()
    }
}
