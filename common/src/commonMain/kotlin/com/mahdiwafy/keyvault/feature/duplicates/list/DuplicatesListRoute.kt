package com.mahdiwafy.keyvault.feature.duplicates.list

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.duplicates.DuplicatesRoute
import com.mahdiwafy.keyvault.feature.navigation.Route

data class DuplicatesListRoute(
    val args: DuplicatesRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        DuplicatesListScreen(args)
    }
}
