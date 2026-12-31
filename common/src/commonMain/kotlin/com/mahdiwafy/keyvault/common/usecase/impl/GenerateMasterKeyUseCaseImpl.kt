package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.measure
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.model.MasterPasswordHash
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterKeyUseCase

class GenerateMasterKeyUseCaseImpl(
    private val logRepository: LogRepository,
    private val cryptoGenerator: CryptoGenerator,
) : GenerateMasterKeyUseCase {
    companion object {
        private const val TAG = "GenerateMasterKeyUseCaseImpl"
    }

    private val utils = GenerateMasterKeyUtils(
        cryptoGenerator = cryptoGenerator,
    )

    override fun invoke(
        password: MasterPassword,
        salt: MasterPasswordHash,
    ): IO<MasterKey> = utils
        .hash(
            password = password.byteArray,
            salt = salt.byteArray,
            kdf = salt.kdf,
        )
        .map { bytes ->
            MasterKey(
                version = FingerprintPassword.Derived.versionOf(salt.kdf),
                byteArray = bytes,
            )
        }
        .measure { ms, _ ->
            val kdf = salt.kdf
            val version = FingerprintPassword.Derived.versionOf(kdf)
            val msg = "Generated a master key v${version.raw} ($kdf) in $ms"
            logRepository.add(TAG, msg)
        }
}
