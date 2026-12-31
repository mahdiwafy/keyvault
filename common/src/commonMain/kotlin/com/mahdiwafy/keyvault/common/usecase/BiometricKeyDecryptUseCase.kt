package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.platform.LeBiometricCipher

interface BiometricKeyDecryptUseCase : (
    IO<LeBiometricCipher>,
    ByteArray,
) -> IO<ByteArray>
