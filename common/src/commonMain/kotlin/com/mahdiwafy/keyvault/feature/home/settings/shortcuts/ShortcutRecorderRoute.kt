package com.mahdiwafy.keyvault.feature.home.settings.shortcuts

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.GlobalShortcutAction
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

data class ShortcutRecorderRoute(
    val action: GlobalShortcutAction,
) : DialogRoute {
    @Composable
    override fun Content() = ShortcutRecorderScreen(action)
}
