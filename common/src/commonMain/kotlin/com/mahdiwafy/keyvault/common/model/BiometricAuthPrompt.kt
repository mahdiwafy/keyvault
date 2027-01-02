package com.mahdiwafy.keyvault.common.model

import arrow.core.Either
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.platform.LeBiometricCipher

sealed interface PureBiometricAuthPrompt

class BiometricAuthPrompt(
    val title: TextHolder,
    val text: TextHolder? = null,
    val cipher: LeBiometricCipher,
    val requireConfirmation: Boolean,
    /** Accept Class 2 (weak) biometrics such as face unlock. */
    val weak: Boolean = false,
    /**
     * Called when the user either failed the authentication or
     * successfully passed it.
     */
    val onComplete: (
        result: Either<BiometricAuthException, LeBiometricCipher>,
    ) -> Unit,
) : PureBiometricAuthPrompt

class BiometricAuthPromptSimple(
    val title: TextHolder,
    val text: TextHolder? = null,
    val requireConfirmation: Boolean,
    /** Accept Class 2 (weak) biometrics such as face unlock. */
    val weak: Boolean = false,
    /**
     * Called when the user either failed the authentication or
     * successfully passed it.
     */
    val onComplete: (
        result: Either<BiometricAuthException, Unit>,
    ) -> Unit,
) : PureBiometricAuthPrompt
