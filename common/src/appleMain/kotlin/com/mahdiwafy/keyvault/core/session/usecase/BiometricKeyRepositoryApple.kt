package com.mahdiwafy.keyvault.core.session.usecase

import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.keychain.KeychainIds
import com.mahdiwafy.keyvault.common.service.keychain.KeychainRepository

class BiometricKeyRepositoryApple(
    private val keychainRepository: KeychainRepository,
) : BiometricKeyRepository {

    override fun delete() = keychainRepository
        .delete(KeychainIds.BIOMETRIC_UNLOCK.value)
        .map { Unit }
}
