package com.mahdiwafy.keyvault.provider.bitwarden.crypto

import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.provider.bitwarden.entity.ProfileEntity
import com.mahdiwafy.keyvault.nativecrypto.NativeBitwardenContentFormat

/**
 * The crypto of one unlocked Bitwarden account: its [keyring] and the
 * [codec] that encrypts with it.
 */
class BitwardenAccountCrypto(
    val codec: EncStringCodec,
    val keyring: BitwardenKeyring,
) {
    val base64Service: Base64Service get() = codec.base64Service

    fun encryptor(key: BitwardenSymmetricKey): FieldCrypto = FieldEncryptor(codec, key)

    fun decryptor(key: BitwardenSymmetricKey): FieldCrypto = FieldDecryptor(codec, key)

    /** Encrypts with the key of [organizationId], or of the user's own items. */
    fun encryptor(organizationId: String?): FieldCrypto = encryptor(keyring.keyFor(organizationId))

    /** Decrypts with the key of [organizationId], or of the user's own items. */
    fun decryptor(organizationId: String?): FieldCrypto = decryptor(keyring.keyFor(organizationId))

    /** Unwraps a key that [key] wraps. */
    fun unwrapKey(
        cipherText: String,
        key: BitwardenSymmetricKey,
    ): BitwardenSymmetricKey = codec
        .open(cipherText, key, NativeBitwardenContentFormat.SYMMETRIC_KEY)
        .let(BitwardenSymmetricKey::of)
}

/** Login verification and sync use the same key unwrapping and signed account checks. */
internal fun BitwardenToken.accountCrypto(
    profile: ProfileEntity,
    cipherEncryptor: CipherEncryptor,
    base64Service: Base64Service,
): BitwardenAccountCrypto {
    val codec = EncStringCodec(cipherEncryptor, base64Service)
    val masterKey = BitwardenSymmetricKey.of(
        base64Service.decode(key.encryptionKeyBase64) + base64Service.decode(key.macKeyBase64),
    )
    val userKey = key.userKeyBase64
        ?.let(base64Service::decode)
        ?.let(BitwardenSymmetricKey::of)
    return BitwardenAccountCrypto(
        codec,
        BitwardenKeyring.unwrap(codec, masterKey, profile, userKeyOverride = userKey),
    )
}
