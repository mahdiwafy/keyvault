package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.util.foundation.constantTimeEquals
import com.mahdiwafy.keyvault.common.exception.YubiKeyUnlockDecryptException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.handleErrorWith
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.Fingerprint
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.YUBIKEY_UNLOCK_HKDF_INFO
import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByYubiKeyRequest
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByYubiKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.YubiKeyUnlockAvailability
import com.mahdiwafy.keyvault.common.service.crypto.SymmetricCryptoKey2

class ConfirmAccessByYubiKeyUseCaseImpl(
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
    private val getVaultSession: GetVaultSession,
    private val cryptoGenerator: CryptoGenerator,
    private val cipherEncryptor: CipherEncryptor,
    private val yubiKeyUnlockAvailability: YubiKeyUnlockAvailability,
) : ConfirmAccessByYubiKeyUseCase {
    override fun invoke(): IO<ConfirmAccessByYubiKeyRequest?> = ioEffect {
        if (!yubiKeyUnlockAvailability.isSupported()) {
            return@ioEffect null
        }

        val session = getVaultSession().toIO().bind()
        if (session !is MasterSession.Key) {
            return@ioEffect null
        }

        val fingerprint = keyReadWriteRepository.get().toIO().bind()
            ?: return@ioEffect null
        val protector = fingerprint.yubiKey
            ?: return@ioEffect null

        ConfirmAccessByYubiKeyRequest(
            slot = protector.slot,
            challenge = protector.challenge,
            confirm = { response ->
                confirmYubiKeyResponse(
                    fingerprint = fingerprint,
                    session = session,
                    response = response,
                )
            },
        )
    }

    private fun confirmYubiKeyResponse(
        fingerprint: Fingerprint,
        session: MasterSession.Key,
        response: ByteArray,
    ): IO<Unit> = decryptYubiKeyMasterKey(
        fingerprint = fingerprint,
        response = response,
    ).flatMap { restoredMasterKey ->
        // Compare the key bytes only: a vault migrated during this session keeps
        // its old version label until the next unlock.
        if (restoredMasterKey.byteArray.constantTimeEquals(session.masterKey.byteArray)) {
            ioUnit()
        } else {
            ioRaise(
                YubiKeyUnlockDecryptException(
                    IllegalStateException("YubiKey response does not match the active session."),
                ),
            )
        }
    }

    private fun decryptYubiKeyMasterKey(
        fingerprint: Fingerprint,
        response: ByteArray,
    ): IO<MasterKey> = ioEffect {
        val protector = requireNotNull(fingerprint.yubiKey)
        val wrappingKey = cryptoGenerator.hkdf(
            seed = response,
            salt = protector.hkdfSalt,
            info = YUBIKEY_UNLOCK_HKDF_INFO.encodeToByteArray(),
            length = 64,
        )
        val plainBytes = cipherEncryptor.decode2(
            cipher = protector.encryptedMasterKey,
            symmetricCryptoKey = SymmetricCryptoKey2(wrappingKey),
        ).data
        MasterKey(
            version = fingerprint.version,
            byteArray = plainBytes,
        )
    }.handleErrorWith { e ->
        if (e is YubiKeyUnlockDecryptException) {
            ioRaise(e)
        } else {
            ioRaise(YubiKeyUnlockDecryptException(e))
        }
    }
}
