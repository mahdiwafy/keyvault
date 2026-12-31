package com.mahdiwafy.keyvault.core.session.util

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.platform.LeCipher
import kotlinx.coroutines.Dispatchers

actual fun ByteArray.encode(cipher: IO<LeCipher>) = cipher
    .effectMap(Dispatchers.Default) { c ->
        synchronized(c) {
            c.doFinal(this)
        }
    }

actual fun IO<ByteArray>.encode(cipher: IO<LeCipher>) = this
    .flatMap { bytes ->
        bytes.encode(cipher)
    }
