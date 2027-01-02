package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.flatTap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.FingerprintWeakBiometric
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.WithBiometric
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.SymmetricCryptoKey2
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.updateIfMaster
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.DisableWeakBiometric
import com.mahdiwafy.keyvault.common.usecase.EnableWeakBiometric
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsTap

class EnableWeakBiometricImpl(
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
    private val getVaultSession: GetVaultSession,
    private val biometricStatusUseCase: BiometricStatusUseCase,
    private val cryptoGenerator: CryptoGenerator,
    private val cipherEncryptor: CipherEncryptor,
    private val base64Service: Base64Service,
) : EnableWeakBiometric {
    override fun invoke() = ioEffect {
        val session = getVaultSession().toIO().bind()
        val tokens = keyReadWriteRepository.get().toIO().bind()
        require(tokens != null && session is MasterSession.Key) {
            "Can not enable weak biometrics without a live session."
        }
        val biometric = biometricStatusUseCase().toIO().bind()
        require((biometric as? BiometricStatus.Available)?.weakAvailable == true) {
            "This device has no weak (Class 2) biometric enrolled."
        }
        WithBiometric(
            // Weak unlock has no CryptoObject cipher; the settings UI
            // verifies with a simple BIOMETRIC_WEAK prompt instead.
            getCipher = { throw IllegalStateException("Weak biometric unlock has no cipher.") },
            getCreateIo = { ioEffect {
                val wrappingKey = cryptoGenerator.seed(
                    FingerprintWeakBiometric.WRAPPING_KEY_LENGTH,
                )
                val hkdfSalt = cryptoGenerator.seed(FingerprintWeakBiometric.SALT_LENGTH)
                val derived = cryptoGenerator.hkdf(
                    seed = wrappingKey,
                    salt = hkdfSalt,
                    info = FingerprintWeakBiometric.HKDF_INFO.encodeToByteArray(),
                    length = 64,
                )
                val wrapped = try {
                    cipherEncryptor.encode2(
                        CipherEncryptor.Type.AesCbc256_HmacSha256_B64,
                        session.masterKey.byteArray,
                        SymmetricCryptoKey2(derived),
                    )
                } finally {
                    derived.fill(0)
                }
                val protector = FingerprintWeakBiometric(
                    wrappingKeyBase64 = base64Service.encodeToString(wrappingKey),
                    hkdfSaltBase64 = base64Service.encodeToString(hkdfSalt),
                    wrappedMasterKey = wrapped,
                ).also { it.validate(base64Service) }
                wrappingKey.fill(0)
                keyReadWriteRepository.updateIfMaster(tokens.master) { latest ->
                    latest.copy(weakBiometric = protector)
                }.bind()
            } },
            weak = true,
        )
    }
}

class DisableWeakBiometricImpl(
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
    private val biometricKeyRepository: BiometricKeyRepository,
) : DisableWeakBiometric {
    override fun invoke() = keyReadWriteRepository.get()
        .toIO()
        .flatMap { tokens ->
            val clearIo = if (tokens?.weakBiometric != null) {
                keyReadWriteRepository.update { latest ->
                    latest?.copy(weakBiometric = null)
                }
            } else {
                ioUnit()
            }
            clearIo.flatTap {
                biometricKeyRepository.deleteWeak()
                    .crashlyticsTap()
                    .attempt()
            }
        }
}
