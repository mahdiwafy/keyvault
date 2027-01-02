package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.platform.LeBiometricCipher

sealed interface BiometricStatus {
    class Available(
        /**
         * Creates a cipher to use with a biometric
         * prompt.
         */
        val createCipher: suspend (BiometricPurpose) -> LeBiometricCipher,
        /** Whether a Class 3 (strong) biometric is enrolled. */
        val strongAvailable: Boolean = true,
        /** Whether a Class 2 (weak) biometric, e.g. face unlock, is enrolled. */
        val weakAvailable: Boolean = false,
    ) : BiometricStatus

    data object Unavailable : BiometricStatus
}
