package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.common.service.text.Base64Service
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * Weak (Class 2) biometric unlock protector, e.g. Samsung face unlock.
 * The master key is encrypted under an Android Keystore key that
 * requires BIOMETRIC_WEAK authentication and is invalidated when the
 * enrolled biometrics change; only the IV and ciphertext are stored.
 * This is deliberately weaker than the Class 3 biometric protector:
 * a Class 2 face unlock can be fooled more easily than a fingerprint,
 * so enrollment is opt-in and off by default.
 *
 * [failedAttempts] is persisted; at [MAX_FAILED_ATTEMPTS] the
 * protector is deleted and the master password is required again.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class FingerprintWeakBiometric(
    val ivBase64: String,
    val encryptedMasterKeyBase64: String,
    @EncodeDefault val failedAttempts: Int = 0,
    @EncodeDefault val version: Int = 1,
) {
    fun validate(base64: Base64Service) {
        require(version == 1)
        require(base64.decode(ivBase64).size in 12..32)
        require(base64.decode(encryptedMasterKeyBase64).size in 16..256)
        require(failedAttempts in 0 until MAX_FAILED_ATTEMPTS)
    }

    companion object {
        const val MAX_FAILED_ATTEMPTS = 5
    }
}
