package com.mahdiwafy.keyvault.feature.generator.history

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

object GeneratorHistoryRoute : Route {
    override val descriptor get() = RouteDescriptor.GeneratorHistory

    @Composable
    override fun Content() {
        GeneratorHistoryScreen()
    }
}
