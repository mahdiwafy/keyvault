package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.common.service.text.Base64Service
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * PIN unlock protector: an authenticated, encrypted copy of the local
 * vault master key. The wrapping key is derived from the PIN with
 * Argon2id ([salt], [iterations], [memoryKib], [parallelism]) and then
 * expanded with HKDF ([hkdfSalt]); the PIN itself is never stored.
 *
 * [failedAttempts] is persisted so the attempt limit survives process
 * restarts. When it reaches [MAX_FAILED_ATTEMPTS] the protector is
 * deleted and the master password is required again.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class FingerprintPin(
    val salt: String,
    val hkdfSalt: String,
    val encryptedMasterKey: String,
    val iterations: Int,
    val memoryKib: Int,
    val parallelism: Int,
    @EncodeDefault val failedAttempts: Int = 0,
    @EncodeDefault val version: Int = 1,
) {
    fun validate(base64: Base64Service) {
        require(version == 1)
        require(base64.decode(salt).size == SALT_LENGTH)
        require(base64.decode(hkdfSalt).size == SALT_LENGTH)
        require(encryptedMasterKey.startsWith("2."))
        // Bounds mirror what enrollment writes, widened so a future
        // parameter bump does not invalidate existing protectors, but
        // capped so a tampered store cannot force a huge derivation.
        require(iterations in 1..MAX_ITERATIONS)
        require(memoryKib in MIN_MEMORY_KIB..MAX_MEMORY_KIB)
        require(parallelism in 1..MAX_PARALLELISM)
        require(failedAttempts in 0 until MAX_FAILED_ATTEMPTS)
    }

    companion object {
        const val SALT_LENGTH = 32
        const val MIN_PIN_LENGTH = 4
        const val MAX_PIN_LENGTH = 8
        const val MAX_FAILED_ATTEMPTS = 5

        // Argon2id parameters for new PINs: same cost class as the
        // master password derivation (MasterKdf.Argon2id.V1), because a
        // short PIN has little entropy and the derivation cost is the
        // main defence against offline guessing.
        const val DEFAULT_ITERATIONS = 3
        const val DEFAULT_MEMORY_KIB = 65536 // 64 MiB
        const val DEFAULT_PARALLELISM = 4

        private const val MAX_ITERATIONS = 10
        private const val MIN_MEMORY_KIB = 8192 // 8 MiB
        private const val MAX_MEMORY_KIB = 262144 // 256 MiB
        private const val MAX_PARALLELISM = 16

        fun isValidPin(pin: String): Boolean =
            pin.length in MIN_PIN_LENGTH..MAX_PIN_LENGTH && pin.all { it.isDigit() }
    }
}
