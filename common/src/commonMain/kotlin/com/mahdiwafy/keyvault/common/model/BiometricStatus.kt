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
        /**
         * Creates a cipher bound to a Class 2 (weak) biometric, e.g.
         * Samsung face unlock, or null when the platform/device has no
         * weak biometric enrolled. Only Android provides this.
         */
        val weakCreateCipher: (suspend (BiometricPurpose) -> LeBiometricCipher)? = null,
    ) : BiometricStatus

    data object Unavailable : BiometricStatus
}
