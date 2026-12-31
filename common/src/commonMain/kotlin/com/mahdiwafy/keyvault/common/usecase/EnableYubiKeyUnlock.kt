package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface EnableYubiKeyUnlock {
    operator fun invoke(
        slot: Int,
        challenge: ByteArray,
        response: ByteArray,
    ): IO<Unit>
}
