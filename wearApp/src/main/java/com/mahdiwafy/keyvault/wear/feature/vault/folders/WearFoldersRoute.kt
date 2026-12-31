package com.mahdiwafy.keyvault.wear.feature.vault.folders

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.home.vault.folders.FoldersRoute
import com.mahdiwafy.keyvault.feature.navigation.Route

data class WearFoldersRoute(
    val args: FoldersRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        WearFoldersScreen(
            args = args,
        )
    }
}
