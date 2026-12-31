package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyDecryptUseCase
import com.mahdiwafy.keyvault.platform.LeBiometricCipher
import com.mahdiwafy.keyvault.platform.encode

class BiometricKeyDecryptUseCaseImpl : BiometricKeyDecryptUseCase {
    override fun invoke(
        cipher: IO<LeBiometricCipher>,
        encryptedMasterKey: ByteArray,
    ): IO<ByteArray> = encryptedMasterKey
        .encode(cipher)
}