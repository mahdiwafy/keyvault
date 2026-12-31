package com.mahdiwafy.keyvault.feature.tfa.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

data class TwoFaServiceViewFullRoute(
    val args: TwoFaServiceViewDialogRoute.Args,
) : Route {
    @Composable
    override fun Content() {
        TwoFaServiceViewFullScreen(
            args = args,
        )
    }
}
