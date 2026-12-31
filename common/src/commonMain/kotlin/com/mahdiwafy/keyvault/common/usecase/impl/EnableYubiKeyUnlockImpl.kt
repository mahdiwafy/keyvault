package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.FingerprintYubiKey
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.YUBIKEY_UNLOCK_HKDF_INFO
import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.updateIfMaster
import com.mahdiwafy.keyvault.common.usecase.EnableYubiKeyUnlock
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.service.crypto.SymmetricCryptoKey2

class EnableYubiKeyUnlockImpl(
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
    private val getVaultSession: GetVaultSession,
    private val cryptoGenerator: CryptoGenerator,
    private val cipherEncryptor: CipherEncryptor,
) : EnableYubiKeyUnlock {
    companion object {
        private const val HKDF_LENGTH = 64
        private const val HKDF_SALT_LENGTH = 32
    }

    override fun invoke(
        slot: Int,
        challenge: ByteArray,
        response: ByteArray,
    ) = com.mahdiwafy.keyvault.common.io.ioEffect {
        require(slot == 1 || slot == 2) {
            "YubiKey slot must be 1 or 2."
        }

        val session = getVaultSession().toIO().bind()
        val tokens = keyReadWriteRepository.get().toIO().bind()
        require(tokens != null) {
            "Can not enable YubiKey unlock without persisted vault data."
        }
        require(session is MasterSession.Key) {
            "Can not enable YubiKey unlock without a live session."
        }

        val hkdfSalt = cryptoGenerator.seed(length = HKDF_SALT_LENGTH)
        val wrappingKey = cryptoGenerator.hkdf(
            seed = response,
            salt = hkdfSalt,
            info = YUBIKEY_UNLOCK_HKDF_INFO.encodeToByteArray(),
            length = HKDF_LENGTH,
        )
        val encryptedMasterKey = cipherEncryptor.encode2(
            cipherType = CipherEncryptor.Type.AesCbc256_HmacSha256_B64,
            plainText = session.masterKey.byteArray,
            symmetricCryptoKey = SymmetricCryptoKey2(wrappingKey),
        )
        val yubiKey = FingerprintYubiKey(
            slot = slot,
            challenge = challenge,
            hkdfSalt = hkdfSalt,
            encryptedMasterKey = encryptedMasterKey,
        )
        keyReadWriteRepository
            .updateIfMaster(tokens.master) { latest ->
                latest.copy(yubiKey = yubiKey)
            }
            .bind()
    }
}
