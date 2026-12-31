package com.mahdiwafy.keyvault.feature.home.settings.shortcuts

import com.mahdiwafy.keyvault.common.model.GlobalShortcutAction
import com.mahdiwafy.keyvault.common.model.GlobalShortcutBinding
import com.mahdiwafy.keyvault.common.service.shortcut.GlobalShortcutError
import com.mahdiwafy.keyvault.common.service.shortcut.GlobalShortcutRecording

data class ShortcutRecorderState(
    val action: GlobalShortcutAction,
    val busy: Boolean,
    val error: GlobalShortcutError?,
    val startRecording: suspend () -> GlobalShortcutRecording,
    val onSave: (GlobalShortcutBinding) -> Unit,
    val onClearError: () -> Unit,
    val onDismiss: () -> Unit,
)
