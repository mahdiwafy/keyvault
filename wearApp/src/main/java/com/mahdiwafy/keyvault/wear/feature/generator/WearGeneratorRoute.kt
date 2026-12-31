package com.mahdiwafy.keyvault.wear.feature.generator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.generator.GeneratorRoute
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
data class WearGeneratorRoute(
    val args: GeneratorRoute.Args = wearGeneratorArgs(),
) : Route {
    @Composable
    override fun Content() {
        WearGeneratorScreen(
            args = args,
        )
    }
}
