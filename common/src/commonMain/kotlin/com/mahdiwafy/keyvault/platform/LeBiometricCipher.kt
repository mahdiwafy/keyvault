package com.mahdiwafy.keyvault.platform

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatMap
import kotlinx.coroutines.Dispatchers

interface LeBiometricCipher {
    val iv: ByteArray

    fun encode(data: ByteArray): ByteArray

    fun clear() = Unit
}

fun ByteArray.encode(cipher: IO<LeBiometricCipher>) = cipher
    .effectMap(Dispatchers.Default) { c ->
        c.encode(this)
    }

fun IO<ByteArray>.encode(cipher: IO<LeBiometricCipher>) = this
    .flatMap { bytes ->
        bytes.encode(cipher)
    }
