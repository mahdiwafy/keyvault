package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import kotlinx.coroutines.Dispatchers

class DeviceEncryptionKeyUseCase(
    private val cryptoGenerator: CryptoGenerator,
    private val deviceIdUseCase: DeviceIdUseCase,
) : () -> IO<ByteArray> {
    override fun invoke() = deviceIdUseCase()
        .effectMap(Dispatchers.Default) { deviceId ->
            val seed = deviceId.encodeToByteArray()
            cryptoGenerator.hkdf(seed = seed)
        }
}
