package com.mahdiwafy.keyvault.ui.shortcut

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.keyboard.KeyShortcut
import com.mahdiwafy.keyvault.ui.tooltip.Tooltip

@Composable
fun ShortcutTooltip(
    valueOrNull: KeyShortcut?,
    content: @Composable () -> Unit,
) {
    Tooltip(
        valueOrNull = valueOrNull,
        tooltip = { shortcut ->
            val shortcutText = shortcut.toText()
            Text(shortcutText)
        },
        content = content,
    )
}
