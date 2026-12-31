package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.PasswordMismatchException
import com.mahdiwafy.keyvault.common.exception.UnsupportedMasterKdfVersionException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.handleErrorWith
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.AuthResult
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.usecase.AuthConfirmMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterHashUseCase
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterKeyUseCase
import com.mahdiwafy.keyvault.util.foundation.constantTimeEquals
import kotlinx.coroutines.Dispatchers

class AuthConfirmMasterKeyUseCaseImpl(
    private val generateMasterHashUseCase: GenerateMasterHashUseCase,
    private val generateMasterKeyUseCase: GenerateMasterKeyUseCase,
    private val masterKeyWrapping: MasterKeyWrapping,
) : AuthConfirmMasterKeyUseCase {
    override fun invoke(
        token: FingerprintPassword,
    ) = { password: MasterPassword ->
        when (token) {
            is FingerprintPassword.Derived -> confirmDerived(token, password)
            is FingerprintPassword.Wrapped -> confirmWrapped(token, password)
        }
    }

    private fun confirmDerived(
        token: FingerprintPassword.Derived,
        password: MasterPassword,
    ): IO<AuthResult> = generateMasterHashUseCase
        .verifyPassword(token, password)
        .flatMap {
            generateMasterKeyUseCase(password, token.hash)
        }
        .handleErrorWith(
            predicate = { e -> e is UnsupportedMasterKdfVersionException },
        ) {
            ioRaise(PasswordMismatchException())
        }
        .map { key ->
            AuthResult(
                key = key,
                token = token,
            )
        }

    private fun confirmWrapped(
        token: FingerprintPassword.Wrapped,
        password: MasterPassword,
    ): IO<AuthResult> = ioEffect(Dispatchers.Default) {
        // A key derivation this build can not read
        // never opens the vault.
        val kdf = token.kdf as? MasterKdf.Argon2id
            ?: throw PasswordMismatchException()
        val key = masterKeyWrapping.unwrap(
            password = password.byteArray,
            salt = token.salt.byteArray,
            kdf = kdf,
            wrapped = token.wrappedKey,
        )
        AuthResult(
            key = MasterKey(
                version = token.version,
                byteArray = key,
            ),
            token = token,
        )
    }
}

/**
 * Verifies that the [password] gives the master hash of the [token].
 * Only the hash stage runs: the master key is not derived.
 */
internal fun GenerateMasterHashUseCase.verifyPassword(
    token: FingerprintPassword.Derived,
    password: MasterPassword,
): IO<Unit> = invoke(password, token.salt, token.kdf)
    .flatMap { hash ->
        if (hash.byteArray.constantTimeEquals(token.hash.byteArray)) {
            io(Unit)
        } else {
            ioRaise(PasswordMismatchException())
        }
    }
    .handleErrorWith(
        predicate = { e -> e is UnsupportedMasterKdfVersionException },
    ) {
        ioRaise(PasswordMismatchException())
    }
