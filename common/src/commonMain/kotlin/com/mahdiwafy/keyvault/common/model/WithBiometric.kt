package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.platform.LeBiometricCipher

class WithBiometric(
    val getCipher: suspend () -> LeBiometricCipher,
    val getCreateIo: () -> IO<Unit>,
    val weak: Boolean = false,
)