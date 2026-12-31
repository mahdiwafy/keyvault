package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.runCatchingNonFatal
import com.mahdiwafy.keyvault.common.model.AutoUnlockMethod
import com.mahdiwafy.keyvault.common.model.UnlockMethods
import com.mahdiwafy.keyvault.common.model.VaultState.Unlock.AutoPrompt
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyClient
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyOperation
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyResult
import kotlinx.coroutines.flow.first

/** Only the foreground unlock screen invokes the selected device check. */
class DesktopAutoUnlock(
    private val settings: SettingsReadRepository,
    private val yubiKey: YubiKeyClient,
    private val hasFido2Key: suspend () -> Boolean,
) {
    suspend fun prompt(methods: UnlockMethods, yubiKeySlot: Int?): AutoPrompt {
        return runCatchingNonFatal {
            val availability = settings.getAutoUnlockSettings().first().resolve(methods)
            val fallback = availability.biometricFallback == true
            when (val method = availability.selected) {
                AutoUnlockMethod.None -> AutoPrompt.None
                AutoUnlockMethod.Biometric -> AutoPrompt.Biometric
                AutoUnlockMethod.YubiKey -> AutoPrompt.SecurityKey(method, fallback) {
                    val inspection = YubiKeyOperation.Inspect(requireNotNull(yubiKeySlot))
                    (yubiKey.execute(inspection) as YubiKeyResult.SlotStatus).configured
                }
                AutoUnlockMethod.Fido2 -> AutoPrompt.SecurityKey(method, fallback, hasFido2Key)
            }
        }.getOrDefault(AutoPrompt.None)
    }
}
