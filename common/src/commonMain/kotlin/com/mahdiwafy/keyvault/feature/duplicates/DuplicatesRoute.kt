package com.mahdiwafy.keyvault.feature.duplicates

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.DFilter
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.RouteDescriptor

data class DuplicatesRoute(
    val args: Args,
) : Route {
    companion object {
        const val ROUTER_NAME = "duplicates"
    }

    data class Args(
        val filter: DFilter? = null,
    )

    override val descriptor get() = RouteDescriptor.Duplicates(args.filter)

    @Composable
    override fun Content() {
        DuplicatesScreen(args)
    }
}
