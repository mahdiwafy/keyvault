package com.mahdiwafy.keyvault.common.service.shortcut

import com.mahdiwafy.keyvault.autotype.GlobalHotKeyRegistrationResult
import com.mahdiwafy.keyvault.autotype.GlobalHotKeySpec

fun interface GlobalHotKeyRegistrar {
    fun register(
        hotKey: GlobalHotKeySpec,
        onPressed: () -> Unit,
    ): GlobalHotKeyRegistrationResult
}
