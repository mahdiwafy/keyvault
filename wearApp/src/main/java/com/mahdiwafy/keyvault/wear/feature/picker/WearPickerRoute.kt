package com.mahdiwafy.keyvault.wear.feature.picker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.ui.ContextItem

@Stable
data class WearPickerRoute(
    val title: String? = null,
    val actions: List<ContextItem>,
) : DialogRoute {
    @Composable
    override fun Content() {
        WearPickerScreen(
            title = title,
            items = actions,
        )
    }
}
