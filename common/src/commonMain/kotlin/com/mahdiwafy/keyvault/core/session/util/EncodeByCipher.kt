package com.mahdiwafy.keyvault.core.session.util

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.platform.LeCipher

expect fun ByteArray.encode(cipher: IO<LeCipher>): IO<ByteArray>

expect fun IO<ByteArray>.encode(cipher: IO<LeCipher>): IO<ByteArray>
