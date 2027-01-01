package com.mahdiwafy.keyvault.feature.keyvault.unlock

import androidx.compose.runtime.Immutable
import arrow.optics.optics
import com.mahdiwafy.keyvault.common.model.PureBiometricAuthPrompt
import com.mahdiwafy.keyvault.common.model.PureYubiKeyAuthPrompt
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.ui.ContextItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import com.mahdiwafy.keyvault.feature.fido2.Fido2Prompt

@Immutable
@optics
data class UnlockState(
    val sideEffects: SideEffects,
    val options: Options,
    val password: TextFieldModel,
    val unlockVaultByMasterPassword: (() -> Unit)? = null,
    /** PIN entry, present only when PIN unlock is set up. */
    val pin: PinForm? = null,
) {
    /**
     * The PIN form. The master password form stays available at all
     * times: [onUseMasterPassword] switches back to it, and PIN mode
     * is only the initial mode when a PIN is set.
     */
    @Immutable
    data class PinForm(
        val field: TextFieldModel,
        val isPinMode: Boolean,
        val remainingAttempts: Int,
        val unlockVaultByPin: (() -> Unit)? = null,
        val onUsePin: (() -> Unit)? = null,
        val onUseMasterPassword: (() -> Unit)? = null,
    )

    companion object

    /** Shared across unlock windows. Password text and submission stay local to each form. */
    @Immutable
    data class Options(
        val biometric: Biometric? = null,
        val yubiKey: YubiKey? = null,
        val fido2: Fido2? = null,
        val lockReason: String? = null,
        val isLoading: Boolean = false,
        val actions: ImmutableList<ContextItem> = persistentListOf(),
    ) {
        val hasAlternativeUnlock: Boolean
            get() = biometric != null || yubiKey != null || fido2 != null
    }

    @Immutable
    @optics
    data class Biometric(
        val onClick: (() -> Unit)? = null,
    ) {
        companion object
    }

    @Immutable
    @optics
    data class YubiKey(
        val onClick: (() -> Unit)? = null,
    ) {
        companion object
    }

    @Immutable
    data class Fido2(val onClick: (() -> Unit)? = null)

    @Immutable
    @optics
    data class SideEffects(
        val showBiometricPromptFlow: Flow<PureBiometricAuthPrompt>,
        val showYubiKeyPromptFlow: Flow<PureYubiKeyAuthPrompt>,
        val showFido2PromptFlow: Flow<Fido2Prompt> = emptyFlow(),
    ) {
        companion object
    }
}
