package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.platform.LeBiometricCipher

sealed interface BiometricStatus {
    class Available(
        /**
         * Creates a cipher to use with a biometric
         * prompt.
         */
        val createCipher: suspend (BiometricPurpose) -> LeBiometricCipher,
    ) : BiometricStatus

    data object Unavailable : BiometricStatus
}
