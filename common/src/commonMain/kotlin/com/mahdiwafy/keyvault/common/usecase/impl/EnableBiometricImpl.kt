package com.mahdiwafy.keyvault.common.usecase.impl

import arrow.core.partially1
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatten
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.BiometricBindingException
import com.mahdiwafy.keyvault.common.model.BiometricPurpose
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.FingerprintBiometric
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.WithBiometric
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.updateIfMaster
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyEncryptUseCase
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.EnableBiometric
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.util.memoize

class EnableBiometricImpl(
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
    private val getVaultSession: GetVaultSession,
    private val biometricStatusUseCase: BiometricStatusUseCase,
    private val biometricKeyRepository: BiometricKeyRepository,
    private val biometricKeyEncryptUseCase: BiometricKeyEncryptUseCase,
) : EnableBiometric {
    override fun invoke(
        masterSession: MasterSession.Key?,
    ) = ioEffect {
        val session = getVaultSession().toIO().bind()
        val tokens = keyReadWriteRepository.get().toIO().bind()
        require(tokens != null) {
            "Can not enable biometrics without a live session."
        }
        require(session is MasterSession.Key) {
            "Can not enable biometrics without a live session."
        }

        val biometric = biometricStatusUseCase().toIO().bind()
        require(biometric is BiometricStatus.Available) {
            "Can not enable biometrics on an unsupported device."
        }

        val getOrRecreateCipherForEncryption = biometric
            .createCipher
            .partially1(BiometricPurpose.Encrypt)
            // Flat map
            .let { createCipher ->
                // Lambda
                suspend {
                    try {
                        createCipher()
                    } catch (_: BiometricBindingException) {
                        // try to clear the cipher key...
                        biometricKeyRepository.delete().bind()
                        // ...and recreate it.
                        createCipher()
                    }
                }
            }
            // Save the cipher for further use by
            // the code in the block. This allows us to not
            // return the cipher from the action.
            .memoize()
        WithBiometric(
            getCipher = getOrRecreateCipherForEncryption,
            getCreateIo = {
                val masterKey = session.masterKey
                val cipherIo = ioEffect { getOrRecreateCipherForEncryption() }
                biometricKeyEncryptUseCase(cipherIo, masterKey)
                    .effectMap { encryptedMasterKey ->
                        val cipher = getOrRecreateCipherForEncryption()

                        // Save new tokens to the repository.
                        val biometricTokens = FingerprintBiometric(
                            iv = cipher.iv,
                            encryptedMasterKey = encryptedMasterKey,
                        )
                        keyReadWriteRepository.updateIfMaster(tokens.master) { latest ->
                            latest.copy(biometric = biometricTokens)
                        }
                    }
                    .flatten()
            },
        )
    }
}
