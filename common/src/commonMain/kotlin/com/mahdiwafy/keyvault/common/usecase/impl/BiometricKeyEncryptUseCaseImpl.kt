package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyEncryptUseCase
import com.mahdiwafy.keyvault.platform.LeBiometricCipher
import com.mahdiwafy.keyvault.platform.encode

class BiometricKeyEncryptUseCaseImpl : BiometricKeyEncryptUseCase {
    override fun invoke(
        cipher: IO<LeBiometricCipher>,
        masterKey: MasterKey,
    ): IO<ByteArray> = masterKey.byteArray
        .encode(cipher)
}