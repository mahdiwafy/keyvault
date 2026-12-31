package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.measure
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.model.MasterPasswordHash
import com.mahdiwafy.keyvault.common.model.MasterPasswordSalt
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterHashUseCase

class GenerateMasterHashUseCaseImpl(
    private val logRepository: LogRepository,
    private val cryptoGenerator: CryptoGenerator,
) : GenerateMasterHashUseCase {
    companion object {
        private const val TAG = "GenerateMasterHashUseCaseImpl"
    }

    private val utils = GenerateMasterHashUtils(
        cryptoGenerator = cryptoGenerator,
    )

    override fun invoke(
        password: MasterPassword,
        salt: MasterPasswordSalt,
        kdf: MasterKdf,
    ): IO<MasterPasswordHash> = utils
        .hash(
            password = password.byteArray,
            salt = salt.byteArray,
            kdf = kdf,
        )
        .map { bytes ->
            MasterPasswordHash(
                kdf = kdf,
                byteArray = bytes,
            )
        }
        .measure { ms, _ ->
            val version = FingerprintPassword.Derived.versionOf(kdf)
            val msg = "Generated a master hash v${version.raw} ($kdf) in $ms"
            logRepository.add(TAG, msg)
        }
}
