package com.mahdiwafy.keyvault.feature.justgetdata.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

data class JustGetMyDataViewFullRoute(
    val args: JustGetMyDataViewDialogRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        JustGetMyDataViewFullScreen(
            args = args,
        )
    }
}
