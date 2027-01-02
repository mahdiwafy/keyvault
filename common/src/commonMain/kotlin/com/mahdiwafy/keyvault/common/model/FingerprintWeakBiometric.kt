package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.common.service.text.Base64Service
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * Weak (Class 2) biometric unlock protector, e.g. Samsung face unlock.
 *
 * Android Keystore keys and BiometricPrompt CryptoObjects only support
 * Class 3, so this follows the PIN protector pattern instead: the
 * master key is wrapped (HKDF + AES-CBC/HMAC) under a random wrapping
 * key kept in the secure fingerprint store, and only released after a
 * successful BIOMETRIC_WEAK prompt. Honest limit: unlike the Class 3
 * protector, an attacker who extracts the secure store contents can
 * unwrap offline, and Class 2 face unlock is easier to fool than a
 * fingerprint. Enrollment is therefore opt-in and off by default.
 *
 * [failedAttempts] is persisted; at [MAX_FAILED_ATTEMPTS] the
 * protector is deleted and the master password is required again.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class FingerprintWeakBiometric(
    val wrappingKeyBase64: String,
    val hkdfSaltBase64: String,
    val wrappedMasterKey: String,
    @EncodeDefault val failedAttempts: Int = 0,
    @EncodeDefault val version: Int = 1,
) {
    fun validate(base64: Base64Service) {
        require(version == 1)
        require(base64.decode(wrappingKeyBase64).size == WRAPPING_KEY_LENGTH)
        require(base64.decode(hkdfSaltBase64).size == SALT_LENGTH)
        require(wrappedMasterKey.startsWith("2."))
        require(failedAttempts in 0 until MAX_FAILED_ATTEMPTS)
    }

    companion object {
        const val MAX_FAILED_ATTEMPTS = 5
        const val WRAPPING_KEY_LENGTH = 64
        const val SALT_LENGTH = 32
        const val HKDF_INFO = "keyvault-weak-biometric-unlock-v1"
    }
}
