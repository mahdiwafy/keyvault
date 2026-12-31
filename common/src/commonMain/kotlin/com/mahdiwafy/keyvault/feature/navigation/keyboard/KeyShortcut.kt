package com.mahdiwafy.keyvault.feature.navigation.keyboard

import com.mahdiwafy.keyvault.common.model.GlobalShortcutKey

data class KeyShortcut(
    val key: GlobalShortcutKey,
    val isCtrlPressed: Boolean = false,
    val isShiftPressed: Boolean = false,
    val isAltPressed: Boolean = false,
)
