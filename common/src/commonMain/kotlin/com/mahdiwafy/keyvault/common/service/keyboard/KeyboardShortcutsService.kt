package com.mahdiwafy.keyvault.common.service.keyboard

import com.mahdiwafy.keyvault.feature.navigation.keyboard.KeyPress
import com.mahdiwafy.keyvault.platform.WindowId

interface KeyboardShortcutsService {
    fun handle(windowId: WindowId, keyPress: KeyPress): Boolean
}
