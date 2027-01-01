package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.PinUnlockException
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.Argon2Mode
import com.mahdiwafy.keyvault.common.model.FingerprintPin
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.SymmetricCryptoKey2
import com.mahdiwafy.keyvault.common.service.crypto.withHkdfCipherKey
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.updateIfMaster
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import kotlinx.coroutines.flow.first

private val PIN_HKDF_INFO = "keyvault-pin-unlock-v1".encodeToByteArray()

/**
 * PIN unlock, following the same protector pattern as biometric,
 * YubiKey and FIDO2 unlock: the persisted [FingerprintPin] holds the
 * master key encrypted under a key derived from the PIN, never the PIN
 * itself. The master password always remains available as fallback.
 *
 * Callers must gate [setPin] and [disable] behind a fresh master
 * password / biometric confirmation (the settings UI does this with
 * the elevated-access dialog); this service additionally requires a
 * live unlocked session, so a PIN can never be enrolled while locked.
 */
class PinUnlockService(
    private val fingerprints: FingerprintReadWriteRepository,
    private val getVaultSession: GetVaultSession,
    private val crypto: CryptoGenerator,
    private val cipher: CipherEncryptor,
    private val base64: Base64Service,
) {
    /**
     * Sets or replaces the PIN. The session must still be the unlocked
     * one when the write lands, and the master password must not have
     * changed underneath, so a stale enrollment cannot resurrect a PIN
     * after a password change removed it.
     */
    fun setPin(pin: String) = ioEffect {
        require(FingerprintPin.isValidPin(pin)) {
            "PIN must be ${FingerprintPin.MIN_PIN_LENGTH}-${FingerprintPin.MAX_PIN_LENGTH} digits."
        }
        val session = getVaultSession().first()
        require(session is MasterSession.Key) {
            "Can not set a PIN without a live session."
        }
        val before = requireNotNull(fingerprints.get().first())
        val protector = createProtector(session.masterKey, pin)
        fingerprints
            .updateIfMaster(before.master) { current ->
                check(getVaultSession.valueOrNull === session)
                current.copy(pin = protector)
            }
            .bind()
    }

    fun disable() =
        fingerprints.update { current ->
            require(getVaultSession.valueOrNull is MasterSession.Key)
            requireNotNull(current).copy(pin = null)
        }

    /**
     * Derives the wrapping key from [pin] and decrypts the master key.
     * A wrong PIN increments the persisted attempt counter; reaching
     * [FingerprintPin.MAX_FAILED_ATTEMPTS] deletes the protector, so
     * PIN unlock stays off until it is set again after a master
     * password (or biometric) unlock. A correct PIN resets the counter.
     *
     * @throws PinUnlockException on a wrong PIN, including lockout.
     */
    fun unlock(pin: String) = ioEffect {
        val tokens = requireNotNull(fingerprints.get().first())
        val protector = requireNotNull(tokens.pin).also { it.validate(base64) }
        val masterKey = try {
            decrypt(tokens.version, protector, pin)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // Authenticated decryption failed: wrong PIN (or a corrupt
            // protector, which the attempt limit also retires).
            throw recordFailedAttempt(protector)
        }
        if (protector.failedAttempts > 0) {
            fingerprints
                .update { current ->
                    val currentPin = current?.pin
                    if (current == null || currentPin == null ||
                        currentPin.encryptedMasterKey != protector.encryptedMasterKey
                    ) {
                        current
                    } else {
                        current.copy(pin = currentPin.copy(failedAttempts = 0))
                    }
                }
                .bind()
        }
        masterKey
    }

    /**
     * Persists one more failed attempt against [protector] and returns
     * the exception to throw. The protector is deleted once the limit
     * is reached. Only the exact protector that was tried is touched,
     * so a PIN replaced in the meantime is not penalised.
     */
    private suspend fun recordFailedAttempt(protector: FingerprintPin): PinUnlockException {
        var remaining = 0
        fingerprints
            .update { current ->
                val currentPin = current?.pin
                when {
                    current == null || currentPin == null ||
                        currentPin.encryptedMasterKey != protector.encryptedMasterKey ->
                        current

                    currentPin.failedAttempts + 1 >= FingerprintPin.MAX_FAILED_ATTEMPTS ->
                        current.copy(pin = null)

                    else -> {
                        val failed = currentPin.failedAttempts + 1
                        remaining = FingerprintPin.MAX_FAILED_ATTEMPTS - failed
                        current.copy(pin = currentPin.copy(failedAttempts = failed))
                    }
                }
            }
            .bind()
        return PinUnlockException(remainingAttempts = remaining)
    }

    private fun decrypt(
        version: com.mahdiwafy.keyvault.common.model.MasterKdfVersion,
        protector: FingerprintPin,
        pin: String,
    ): MasterKey = withWrappingKey(protector, pin) { key ->
        val bytes = cipher.decode2(protector.encryptedMasterKey, key).data
        MasterKey(version = version, byteArray = bytes)
    }

    private fun createProtector(
        masterKey: MasterKey,
        pin: String,
    ): FingerprintPin {
        val protector = FingerprintPin(
            salt = base64.encodeToString(crypto.seed(FingerprintPin.SALT_LENGTH)),
            hkdfSalt = base64.encodeToString(crypto.seed(FingerprintPin.SALT_LENGTH)),
            encryptedMasterKey = "",
            iterations = FingerprintPin.DEFAULT_ITERATIONS,
            memoryKib = FingerprintPin.DEFAULT_MEMORY_KIB,
            parallelism = FingerprintPin.DEFAULT_PARALLELISM,
        )
        val encrypted = withWrappingKey(protector, pin) { key ->
            cipher.encode2(
                CipherEncryptor.Type.AesCbc256_HmacSha256_B64,
                masterKey.byteArray,
                key,
            )
        }
        return protector.copy(encryptedMasterKey = encrypted)
            .also { it.validate(base64) }
    }

    private inline fun <T> withWrappingKey(
        protector: FingerprintPin,
        pin: String,
        block: (SymmetricCryptoKey2) -> T,
    ): T {
        val pinBytes = pin.encodeToByteArray()
        val derived = try {
            crypto.argon2(
                mode = Argon2Mode.ARGON2_ID,
                seed = pinBytes,
                salt = base64.decode(protector.salt),
                iterations = protector.iterations,
                memoryKb = protector.memoryKib,
                parallelism = protector.parallelism,
            )
        } finally {
            pinBytes.fill(0)
        }
        return try {
            crypto.withHkdfCipherKey(
                seed = derived,
                salt = base64.decode(protector.hkdfSalt),
                info = PIN_HKDF_INFO,
                length = 64,
                block = block,
            )
        } finally {
            derived.fill(0)
        }
    }
}
