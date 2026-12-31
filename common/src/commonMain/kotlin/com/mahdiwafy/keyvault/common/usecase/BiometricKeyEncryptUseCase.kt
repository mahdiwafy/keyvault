package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.platform.LeBiometricCipher

interface BiometricKeyEncryptUseCase : (
    IO<LeBiometricCipher>,
    MasterKey,
) -> IO<ByteArray>
