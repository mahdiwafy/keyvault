package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.MasterPasswordSalt
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterSaltUseCase
import kotlinx.coroutines.Dispatchers

class GenerateMasterSaltUseCaseImpl(
    private val cryptoGenerator: CryptoGenerator,
) : GenerateMasterSaltUseCase {
    companion object {
        private const val SALT_SIZE_BYTES = 64
    }

    override fun invoke(): IO<MasterPasswordSalt> = ioEffect(Dispatchers.Default) {
        cryptoGenerator
            .seed(length = SALT_SIZE_BYTES)
    }.map(::MasterPasswordSalt)
}