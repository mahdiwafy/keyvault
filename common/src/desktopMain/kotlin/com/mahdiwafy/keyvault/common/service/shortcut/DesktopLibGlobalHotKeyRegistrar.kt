package com.mahdiwafy.keyvault.common.service.shortcut

import com.mahdiwafy.keyvault.autotype.GlobalHotKeyRegistrationResult
import com.mahdiwafy.keyvault.autotype.GlobalHotKeyRegistrationFailureReason
import com.mahdiwafy.keyvault.autotype.GlobalHotKeySpec
import com.mahdiwafy.keyvault.autotype.registerGlobalHotKey
import arrow.core.throwIfFatal
import com.mahdiwafy.keyvault.platform.recordException
import com.mahdiwafy.keyvault.platform.recordLog

class DesktopLibGlobalHotKeyRegistrar(
    private val name: String,
) : GlobalHotKeyRegistrar {
    override fun register(
        hotKey: GlobalHotKeySpec,
        onPressed: () -> Unit,
    ): GlobalHotKeyRegistrationResult = try {
        when (val result = registerGlobalHotKey(hotKey) {
            onPressed()
        }) {
            is GlobalHotKeyRegistrationResult.Success -> result
            is GlobalHotKeyRegistrationResult.Failure -> {
                recordLog("$name global hotkey registration failed: ${result.reason}.")
                result
            }
        }
    } catch (e: Throwable) {
        e.throwIfFatal()
        recordLog("$name global hotkey registration failed: ${GlobalHotKeyRegistrationFailureReason.InternalError}.")
        recordException(e)
        GlobalHotKeyRegistrationResult.Failure(GlobalHotKeyRegistrationFailureReason.InternalError)
    }
}
