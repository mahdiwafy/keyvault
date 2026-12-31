package com.mahdiwafy.keyvault.common.service.hibp.passwords.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.PasswordPwnage
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.hibp.HibpRepository
import com.mahdiwafy.keyvault.common.service.hibp.passwords.PasswordPwnageDataSourceRemote
import com.mahdiwafy.keyvault.common.util.toHex
import kotlinx.coroutines.Dispatchers

/**
 * @author Wafy
 */
class PasswordPwnageDataSourceRemoteImpl(
    private val cryptoGenerator: CryptoGenerator,
    private val hibpRepository: HibpRepository,
) : PasswordPwnageDataSourceRemote {
    override fun check(
        password: String,
    ): IO<PasswordPwnage> = ioEffect(Dispatchers.Default) {
        val hash = cryptoGenerator.hashSha1(password.encodeToByteArray())
            .toHex()
            .uppercase()
        hash
    }
        .flatMap(hibpRepository::getPwnedPasswordOccurrences)
        .map { occurrences ->
            PasswordPwnage(
                occurrences = occurrences,
            )
        }
}
