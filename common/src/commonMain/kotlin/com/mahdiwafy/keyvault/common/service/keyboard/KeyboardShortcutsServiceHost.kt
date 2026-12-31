package com.mahdiwafy.keyvault.common.service.keyboard

import com.mahdiwafy.keyvault.feature.navigation.keyboard.KeyPress
import com.mahdiwafy.keyvault.platform.WindowId

interface KeyboardShortcutsServiceHost {
    fun register(windowId: WindowId, block: (KeyPress) -> Boolean): () -> Unit
}
