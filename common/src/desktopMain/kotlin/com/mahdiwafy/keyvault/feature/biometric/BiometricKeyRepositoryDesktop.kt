package com.mahdiwafy.keyvault.feature.biometric

import com.mahdiwafy.keyvault.autotype.biometricsDeleteCredential
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.keychain.KeychainIds
import com.mahdiwafy.keyvault.common.service.keychain.KeychainRepository
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.isPortable

/**
 * Removes the platform credential of the desktop biometric unlock:
 * the Windows Hello protected key, macOS keychain entry, or Linux
 * process-local protected credential.
 */
class BiometricKeyRepositoryDesktop(
    private val keychainRepository: KeychainRepository,
    private val platform: Platform = CurrentPlatform,
) : BiometricKeyRepository {

    override fun delete() = ioEffect {
        if (isPortable) return@ioEffect Unit
        when (platform) {
            is Platform.Desktop.Windows -> {
                biometricsDeleteCredential()
            }

            else -> {
                keychainRepository.delete(KeychainIds.BIOMETRIC_UNLOCK.value)
                    .bind()
            }
        }
        Unit
    }

    override fun exists(): IO<Boolean> = if (isPortable) io(false) else when (platform) {
        // The credential belongs to this process and is gone
        // after a restart, see the native keychain backend.
        is Platform.Desktop.Linux ->
            keychainRepository.contains(KeychainIds.BIOMETRIC_UNLOCK.value)

        else -> io(true)
    }
}
