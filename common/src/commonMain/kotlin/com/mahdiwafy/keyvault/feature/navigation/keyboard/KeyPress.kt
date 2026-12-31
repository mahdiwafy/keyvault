package com.mahdiwafy.keyvault.feature.navigation.keyboard

import com.mahdiwafy.keyvault.common.model.GlobalShortcutKey

/**
 * A key going down, free of any UI toolkit types. Key releases and keys
 * that [GlobalShortcutKey] does not name have no [KeyPress].
 */
data class KeyPress(
    val key: GlobalShortcutKey,
    val isCtrlPressed: Boolean = false,
    val isShiftPressed: Boolean = false,
    val isAltPressed: Boolean = false,
    val isMetaPressed: Boolean = false,
)
