package com.mahdiwafy.keyvault.apple.auth

import com.mahdiwafy.keyvault.apple.KeyVaultCore
import com.mahdiwafy.keyvault.apple.core.CoreControllers
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.dialog.DialogController
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.feature.yubikey.YubiKeyEnrollmentError
import com.mahdiwafy.keyvault.util.yubikey.YubiKeyOperation.Kind
import kotlinx.coroutines.launch
import org.koin.core.scope.Scope

/**
 * Unlocking the vault (master password, biometrics, YubiKey, FIDO2), first-time setup and account
 * sign-in. Reached through [KeyVaultCore.auth].
 */
@Suppress("TooManyFunctions") // One Swift-facing forwarder per bridge action.
class KeyVaultAuthCore internal constructor(
    private val controllers: CoreControllers,
) {
    private val context get() = controllers.context
    private val authPromptHost get() = controllers.authPromptHost
    private val fido2PromptHost get() = controllers.fido2PromptHost
    private val authController get() = controllers.authController
    private val loginRequests get() = controllers.loginRequests

    private fun newFormDialogController() = controllers.newFormDialogController()

    private fun DialogController.formNavigationInterceptor(sessionKoin: Scope) =
        controllers.formNavigationInterceptor(this, sessionKoin)

    fun observeUnlockOptions(
        onChange: (UnlockOptionsSnapshot) -> Unit,
    ): KeyVaultCancellable = authController.observeUnlockOptions(onChange)

    /** Report the unlock screen's visibility; biometric, YubiKey and FIDO2 prompts only appear while it is visible. */
    fun setUnlockScreenVisible(visible: Boolean) = authController.setUnlockScreenVisible(visible)

    fun makeUnlockSession(): MasterPasswordSession = authController.makeUnlockSession()

    fun triggerUnlockBiometric() = authController.triggerUnlockBiometric()

    fun invokeUnlockAction(id: String) = authController.invokeUnlockAction(id)

    fun observeFido2Prompt(
        onChange: (com.mahdiwafy.keyvault.apple.auth.Fido2PromptPhase) -> Unit,
    ): KeyVaultCancellable = fido2PromptHost.observe(onChange)

    fun submitFido2Pin(pin: String) = fido2PromptHost.submitPin(pin)

    fun cancelFido2Prompt() = fido2PromptHost.cancel()

    fun triggerUnlockFido2() = authController.triggerUnlockFido2()

    fun setFido2Unlock(value: Boolean) = authController.setFido2Unlock(value)

    fun cancelYubiKeyPrompt() = authController.cancelYubiKeyPrompt()

    fun triggerUnlockYubiKey() = authController.triggerUnlockYubiKey()

    fun inspectYubiKeySlot(
        slot: Int,
        onResult: (Boolean?, YubiKeyEnrollmentErrorSnapshot?) -> Unit,
    ): KeyVaultCancellable {
        val job = context.scope.launch {
            val result = runCatching { authPromptHost.inspectYubiKeySlot(slot) }
            val error = result.exceptionOrNull()?.let {
                YubiKeyEnrollmentError.from(it, Kind.Inspect, slot)?.snapshot(context.koin.get())
            }
            context.publishOnMain { onResult(result.getOrNull(), error) }
        }
        return KeyVaultCancellable(job)
    }

    fun copyYubiKeyErrorDetails(error: YubiKeyEnrollmentErrorSnapshot) {
        context.koin.get<ClipboardService>().setPrimaryClip(error.details, concealed = false)
    }

    /**
     * [slot] is 1 or 2. With [provision], enabling first writes a fresh secret to the slot; [overwrite] allows
     * replacing an already configured one.
     */
    fun setYubiKeyUnlock(
        value: Boolean,
        slot: Int,
        provision: Boolean,
        overwrite: Boolean,
        onResult: (YubiKeyEnrollmentErrorSnapshot?) -> Unit,
    ) = authController.setYubiKeyUnlock(value, slot, provision, overwrite, onResult)

    fun makeSetupSession(): MasterPasswordSession = authController.makeSetupSession()

    fun makeBitwardenLoginSession(requestId: String? = null): BitwardenLoginSession {
        val dialogs = newFormDialogController()
        return BitwardenLoginSession(
            ctx = context,
            fido2PromptHost = fido2PromptHost,
            request = loginRequests.request(requestId),
            dialogs = com.mahdiwafy.keyvault.apple.dialog.FormDialogsSession(dialogs),
            onDispose = { loginRequests.remove(requestId) },
        ).apply {
            navigationInterceptorProvider = { sessionKoin -> dialogs.formNavigationInterceptor(sessionKoin) }
        }
    }

    fun makeKeePassLoginSession(): KeePassLoginSession = KeePassLoginSession(context)
}
