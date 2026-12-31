package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.model.BiometricPurpose
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.Fingerprint
import com.mahdiwafy.keyvault.common.model.FingerprintBiometric
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.updateIfMaster
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyEncryptUseCase
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/** Re-arm an existing binding only after its master key has been authenticated. */
internal suspend fun rearmBiometricBinding(
    tokens: Fingerprint,
    masterKey: MasterKey,
    biometric: BiometricStatus,
    biometricKeyRepository: BiometricKeyRepository,
    keyReadWriteRepository: FingerprintReadWriteRepository,
    biometricKeyEncryptUseCase: BiometricKeyEncryptUseCase,
): Boolean {
    if (
        tokens.biometric == null ||
        biometric !is BiometricStatus.Available ||
        biometricKeyRepository.exists().bind()
    ) {
        return false
    }
    var saved = false
    try {
        val cipher = biometric.createCipher(BiometricPurpose.Encrypt)
        val encryptedMasterKey = biometricKeyEncryptUseCase(io(cipher), masterKey).bind()
        val binding = FingerprintBiometric(
            iv = cipher.iv,
            encryptedMasterKey = encryptedMasterKey,
        )
        keyReadWriteRepository
            .updateIfMaster(tokens.master) { latest ->
                latest.copy(biometric = binding)
            }
            .bind()
        saved = true
        return true
    } finally {
        if (!saved) {
            // A failed write must not leave a native key paired with the old
            // persisted handle: exists() would otherwise prevent the next retry.
            withContext(NonCancellable) {
                biometricKeyRepository.delete().attempt().bind()
            }
        }
    }
}
