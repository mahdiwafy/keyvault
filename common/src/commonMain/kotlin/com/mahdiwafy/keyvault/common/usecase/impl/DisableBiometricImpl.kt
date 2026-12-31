package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.flatTap
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.DisableBiometric
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsTap

class DisableBiometricImpl(
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
    private val biometricKeyRepository: BiometricKeyRepository,
) : DisableBiometric {
    override fun invoke() = keyReadWriteRepository.get()
        .toIO()
        .flatMap { tokens ->
            val clearBindingIo = if (tokens?.biometric != null) {
                // Clear the latest fingerprint: an outdated
                // copy may hold an old password.
                keyReadWriteRepository
                    .update { latest ->
                        latest?.copy(biometric = null)
                    }
            } else {
                ioUnit()
            }
            clearBindingIo.flatTap {
                // The binding is gone at this point, so a leftover
                // platform key is harmless.
                biometricKeyRepository.delete()
                    .crashlyticsTap()
                    .attempt()
            }
        }
}
