package com.mahdiwafy.keyvault.feature.justdeleteme.directory

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.ui.theme.GlobalExpressive
import com.mahdiwafy.keyvault.ui.theme.LocalExpressive

object JustDeleteMeServiceListRoute : Route {
    @Composable
    override fun Content() {
        JustDeleteMeListScreen()
    }
}
