package com.mahdiwafy.keyvault.common.usecase.impl

import arrow.core.partially1
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatten
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.flatTap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.BiometricBindingException
import com.mahdiwafy.keyvault.common.model.BiometricPurpose
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.FingerprintWeakBiometric
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.WithBiometric
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.updateIfMaster
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyEncryptUseCase
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.DisableWeakBiometric
import com.mahdiwafy.keyvault.common.usecase.EnableWeakBiometric
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.util.memoize
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsTap

class EnableWeakBiometricImpl(
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
    private val getVaultSession: GetVaultSession,
    private val biometricStatusUseCase: BiometricStatusUseCase,
    private val biometricKeyRepository: BiometricKeyRepository,
    private val biometricKeyEncryptUseCase: BiometricKeyEncryptUseCase,
    private val base64Service: Base64Service,
) : EnableWeakBiometric {
    override fun invoke() = ioEffect {
        val session = getVaultSession().toIO().bind()
        val tokens = keyReadWriteRepository.get().toIO().bind()
        require(tokens != null && session is MasterSession.Key) {
            "Can not enable weak biometrics without a live session."
        }
        val biometric = biometricStatusUseCase().toIO().bind()
        val weakCreateCipher = (biometric as? BiometricStatus.Available)?.weakCreateCipher
        require(weakCreateCipher != null) {
            "This device has no weak (Class 2) biometric enrolled."
        }
        val getOrRecreateCipher = weakCreateCipher
            .partially1(BiometricPurpose.Encrypt)
            .let { createCipher ->
                suspend {
                    try {
                        createCipher()
                    } catch (_: BiometricBindingException) {
                        biometricKeyRepository.deleteWeak().bind()
                        createCipher()
                    }
                }
            }
            .memoize()
        WithBiometric(
            getCipher = getOrRecreateCipher,
            getCreateIo = {
                val cipherIo = ioEffect { getOrRecreateCipher() }
                biometricKeyEncryptUseCase(cipherIo, session.masterKey)
                    .effectMap { encryptedMasterKey ->
                        val cipher = getOrRecreateCipher()
                        val protector = FingerprintWeakBiometric(
                            ivBase64 = base64Service.encodeToString(cipher.iv),
                            encryptedMasterKeyBase64 =
                                base64Service.encodeToString(encryptedMasterKey),
                        ).also { it.validate(base64Service) }
                        keyReadWriteRepository.updateIfMaster(tokens.master) { latest ->
                            latest.copy(weakBiometric = protector)
                        }
                    }
                    .flatten()
            },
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
