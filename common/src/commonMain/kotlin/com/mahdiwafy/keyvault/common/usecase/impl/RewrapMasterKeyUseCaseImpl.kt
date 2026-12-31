package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterSaltUseCase
import com.mahdiwafy.keyvault.common.usecase.RewrapMasterKeyUseCase
import kotlinx.coroutines.Dispatchers

class RewrapMasterKeyUseCaseImpl(
    private val masterKeyWrapping: MasterKeyWrapping,
    private val generateMasterSaltUseCase: GenerateMasterSaltUseCase,
) : RewrapMasterKeyUseCase {
    override fun invoke(
        masterKey: MasterKey,
        password: MasterPassword,
        kdf: MasterKdf.Argon2id,
    ): IO<FingerprintPassword.Wrapped> = ioEffect(Dispatchers.Default) {
        val salt = generateMasterSaltUseCase().bind()
        val wrappedKey = masterKeyWrapping.wrap(
            password = password.byteArray,
            salt = salt.byteArray,
            kdf = kdf,
            masterKey = masterKey.byteArray,
        )
        FingerprintPassword.Wrapped(
            kdf = kdf,
            salt = salt,
            wrappedKey = wrappedKey,
        )
    }
}
