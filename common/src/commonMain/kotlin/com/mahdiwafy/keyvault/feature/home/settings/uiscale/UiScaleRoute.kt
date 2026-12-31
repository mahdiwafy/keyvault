package com.mahdiwafy.keyvault.feature.home.settings.uiscale

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

data object UiScaleRoute : DialogRoute {
    @Composable
    override fun Content() = UiScaleScreen()
}
