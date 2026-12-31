package com.mahdiwafy.keyvault.core.session.util

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.platform.LeCipher

actual fun ByteArray.encode(cipher: IO<LeCipher>): IO<ByteArray> =
    ioRaise(UnsupportedOperationException("Platform cipher is not supported on iOS yet."))

actual fun IO<ByteArray>.encode(cipher: IO<LeCipher>): IO<ByteArray> =
    ioRaise(UnsupportedOperationException("Platform cipher is not supported on iOS yet."))
