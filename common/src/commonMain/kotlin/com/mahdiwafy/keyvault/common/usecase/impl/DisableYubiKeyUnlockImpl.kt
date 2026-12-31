package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.DisableYubiKeyUnlock

class DisableYubiKeyUnlockImpl(
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
) : DisableYubiKeyUnlock {
    override fun invoke() = keyReadWriteRepository.get()
        .toIO()
        .flatMap { tokens ->
            if (tokens?.yubiKey != null) {
                // Clear the latest fingerprint: an outdated
                // copy may hold an old password.
                return@flatMap keyReadWriteRepository.update { latest ->
                    latest?.copy(yubiKey = null)
                }
            }

            ioUnit()
        }
}
