package com.mahdiwafy.keyvault.common.model

sealed interface BiometricPurpose {
    data object Encrypt : BiometricPurpose

    data class Decrypt(
        val iv: DKey,
    ) : BiometricPurpose
}
