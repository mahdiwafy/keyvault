package com.mahdiwafy.keyvault.common.usecase.impl

import arrow.core.Either
import com.mahdiwafy.keyvault.common.exception.PasswordMismatchException
import com.mahdiwafy.keyvault.common.exception.UnsupportedMasterKdfVersionException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bindBlocking
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.model.MasterPasswordHash
import com.mahdiwafy.keyvault.common.model.MasterPasswordSalt
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterHashUseCase
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterKeyUseCase
import com.mahdiwafy.keyvault.crypto.NativeCipherEncryptor
import com.mahdiwafy.keyvault.crypto.NativeCryptoGenerator
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.fail

class AuthConfirmMasterKeyUseCaseImplTest {
    private val unsupported = MasterKdf.Unsupported(MasterKdfVersion.fromRaw(999))

    private val cryptoGenerator = NativeCryptoGenerator()

    private val cipherEncryptor = NativeCipherEncryptor(
        cryptoGenerator = cryptoGenerator,
        base64Service = Base64ServiceImpl(),
    )

    @Test
    fun `unsupported hash version maps to password mismatch`() {
        val generateMasterHashUseCase = object : GenerateMasterHashUseCase {
            override fun invoke(
                password: MasterPassword,
                salt: MasterPasswordSalt,
                kdf: MasterKdf,
            ): IO<MasterPasswordHash> = ioRaise(
                UnsupportedMasterKdfVersionException(
                    version = (kdf as MasterKdf.Unsupported).version,
                    type = "master-hash",
                ),
            )
        }
        val generateMasterKeyUseCase = object : GenerateMasterKeyUseCase {
            override fun invoke(
                password: MasterPassword,
                salt: MasterPasswordHash,
            ): IO<MasterKey> = ioRaise(
                AssertionError("master key generation must not run"),
            )
        }
        val useCase = AuthConfirmMasterKeyUseCaseImpl(
            generateMasterHashUseCase = generateMasterHashUseCase,
            generateMasterKeyUseCase = generateMasterKeyUseCase,
            masterKeyWrapping = MasterKeyWrapping(
                cryptoGenerator = cryptoGenerator,
                cipherEncryptor = cipherEncryptor,
            ),
        )

        val result = useCase(
            token = FingerprintPassword.Derived(
                kdf = unsupported,
                hash = MasterPasswordHash(
                    kdf = unsupported,
                    byteArray = byteArrayOf(9, 8, 7),
                ),
                salt = MasterPasswordSalt(byteArrayOf(1, 2, 3)),
            ),
        )(MasterPassword.of("password"))
            .attempt()
            .bindBlocking()

        when (result) {
            is Either.Left -> assertIs<PasswordMismatchException>(result.value)
            is Either.Right -> fail("expected a failure")
        }
    }

    @Test
    fun `unsupported key version maps to password mismatch`() {
        val persistedHash = MasterPasswordHash(
            kdf = unsupported,
            byteArray = byteArrayOf(9, 8, 7),
        )
        val generateMasterHashUseCase = object : GenerateMasterHashUseCase {
            override fun invoke(
                password: MasterPassword,
                salt: MasterPasswordSalt,
                kdf: MasterKdf,
            ): IO<MasterPasswordHash> = io(persistedHash)
        }
        val generateMasterKeyUseCase = object : GenerateMasterKeyUseCase {
            override fun invoke(
                password: MasterPassword,
                salt: MasterPasswordHash,
            ): IO<MasterKey> = ioRaise(
                UnsupportedMasterKdfVersionException(
                    version = (salt.kdf as MasterKdf.Unsupported).version,
                    type = "master-key",
                ),
            )
        }
        val useCase = AuthConfirmMasterKeyUseCaseImpl(
            generateMasterHashUseCase = generateMasterHashUseCase,
            generateMasterKeyUseCase = generateMasterKeyUseCase,
            masterKeyWrapping = MasterKeyWrapping(
                cryptoGenerator = cryptoGenerator,
                cipherEncryptor = cipherEncryptor,
            ),
        )

        val result = useCase(
            token = FingerprintPassword.Derived(
                kdf = unsupported,
                hash = persistedHash,
                salt = MasterPasswordSalt(byteArrayOf(1, 2, 3)),
            ),
        )(MasterPassword.of("password"))
            .attempt()
            .bindBlocking()

        when (result) {
            is Either.Left -> assertIs<PasswordMismatchException>(result.value)
            is Either.Right -> fail("expected a failure")
        }
    }
}
