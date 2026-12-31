package com.mahdiwafy.keyvault.feature.editor.keyboard

import com.mahdiwafy.keyvault.common.model.GlobalShortcutKey
import com.mahdiwafy.keyvault.feature.navigation.keyboard.KeyShortcut
import com.mahdiwafy.keyvault.feature.navigation.keyboard.interceptKeyEvents
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import kotlinx.coroutines.flow.Flow

internal val editorSaveShortcut = KeyShortcut(
    key = GlobalShortcutKey.S,
    isCtrlPressed = true,
)

internal fun RememberStateFlowScope.editorSaveShortcuts(onSave: Flow<(() -> Unit)?>) {
    interceptKeyEvents(
        editorSaveShortcut to onSave,
        KeyShortcut(
            key = GlobalShortcutKey.Enter,
            isCtrlPressed = true,
        ) to onSave,
    )
}
