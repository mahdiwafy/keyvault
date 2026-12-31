package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AuthResult
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.usecase.AuthGenerateMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.RewrapMasterKeyUseCase

class AuthGenerateMasterKeyUseCaseImpl(
    private val cryptoGenerator: CryptoGenerator,
    private val rewrapMasterKeyUseCase: RewrapMasterKeyUseCase,
) : AuthGenerateMasterKeyUseCase {
    override fun invoke(
        kdf: MasterKdf.Argon2id,
    ) = { password: MasterPassword ->
        ioEffect {
            val key = MasterKey(
                version = MasterKdfVersion.V2,
                byteArray = cryptoGenerator.seed(MasterKeyWrapping.MASTER_KEY_SIZE),
            )
            // Wipe the new key if it never leaves this function.
            @Suppress("TooGenericExceptionCaught")
            val token = try {
                rewrapMasterKeyUseCase(key, password, kdf).bind()
            } catch (e: Throwable) {
                key.byteArray.fill(0)
                throw e
            }
            AuthResult(
                key = key,
                token = token,
            )
        }
    }
}
