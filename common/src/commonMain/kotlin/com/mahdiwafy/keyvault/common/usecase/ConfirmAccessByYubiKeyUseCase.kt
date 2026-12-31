package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

interface ConfirmAccessByYubiKeyUseCase : () -> IO<ConfirmAccessByYubiKeyRequest?>

data class ConfirmAccessByYubiKeyRequest(
    val slot: Int,
    val challenge: ByteArray,
    val confirm: (ByteArray) -> IO<Unit>,
)
