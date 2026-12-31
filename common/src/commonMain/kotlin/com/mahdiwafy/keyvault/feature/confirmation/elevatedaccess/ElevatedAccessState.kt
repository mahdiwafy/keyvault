package com.mahdiwafy.keyvault.feature.confirmation.elevatedaccess

import androidx.compose.runtime.Immutable
import arrow.optics.optics
import com.mahdiwafy.keyvault.common.model.BiometricAuthPrompt
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.keyvault.unlock.UnlockState
import kotlinx.coroutines.flow.Flow

@Immutable
data class ElevatedAccessState(
    val content: Loadable<Content> = Loadable.Loading,
    val onDeny: (() -> Unit)? = null,
    val onConfirm: (() -> Unit)? = null,
) {
    @Immutable
    data class Content(
        val sideEffects: UnlockState.SideEffects,
        val password: TextFieldModel,
        val biometric: Biometric? = null,
        val yubiKey: YubiKey? = null,
        val isLoading: Boolean = false,
    )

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
    @optics
    data class SideEffects(
        val showBiometricPromptFlow: Flow<BiometricAuthPrompt>,
    ) {
        companion object
    }
}
