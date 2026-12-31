package com.mahdiwafy.keyvault.feature.watchtower

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.mahdiwafy.keyvault.common.model.DFilter
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor
import com.mahdiwafy.keyvault.ui.theme.GlobalExpressive
import com.mahdiwafy.keyvault.ui.theme.LocalExpressive

data class WatchtowerRoute(
    val args: Args = Args(),
) : Route {
    override val descriptor
        get() = RouteDescriptor.Watchtower(
            filter = args.filter,
        )

    data class Args(
        val filter: DFilter? = null,
    )

    @Composable
    override fun Content() {
        CompositionLocalProvider(
            LocalExpressive provides GlobalExpressive.current,
        ) {
            WatchtowerScreen(
                args = args,
            )
        }
    }
}
