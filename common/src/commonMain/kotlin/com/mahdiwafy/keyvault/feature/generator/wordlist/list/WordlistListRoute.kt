package com.mahdiwafy.keyvault.feature.generator.wordlist.list

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

object WordlistListRoute : Route {
    override val descriptor get() = RouteDescriptor.WordlistList

    @Composable
    override fun Content() {
        WordlistListScreen()
    }
}
