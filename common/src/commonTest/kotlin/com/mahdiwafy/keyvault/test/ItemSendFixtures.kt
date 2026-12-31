package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.nativecrypto.NativeBitwardenContentFormat
import com.mahdiwafy.keyvault.provider.bitwarden.codec.blob.CipherBlob
import com.mahdiwafy.keyvault.provider.bitwarden.codec.blob.SealedCipherDocument
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenSymmetricKey
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.EncStringCodec
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.makeSendCryptoKey
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.makeSendCryptoKeyMaterial
import com.mahdiwafy.keyvault.provider.bitwarden.entity.SendAuthTypeEntity
import com.mahdiwafy.keyvault.provider.bitwarden.entity.SendEntity
import com.mahdiwafy.keyvault.provider.bitwarden.entity.SendItemEntity
import com.mahdiwafy.keyvault.provider.bitwarden.entity.SendItemMetadataEntity
import com.mahdiwafy.keyvault.provider.bitwarden.entity.SendTypeEntity
import kotlin.time.Instant
import kotlinx.serialization.json.JsonPrimitive

/**
 * An item send of the user of [userKey] that copies [item], sealed with the
 * key of the send as the official clients seal one.
 */
internal fun sealedItemSendEntity(
    codec: EncStringCodec,
    cryptoGenerator: CryptoGenerator,
    userKey: BitwardenSymmetricKey,
    id: String,
    name: String,
    item: BitwardenCipher,
    revisionDate: Instant,
): SendEntity {
    val keyMaterial = cryptoGenerator.makeSendCryptoKeyMaterial()
    val sendKey = BitwardenSymmetricKey.of(cryptoGenerator.makeSendCryptoKey(keyMaterial))
    val data = SealedCipherDocument.seal(
        document = CipherBlob.build(item),
        codec = codec,
        itemKey = sendKey,
    )
    return SendEntity(
        id = id,
        accessId = "access-$id",
        key = codec.seal(keyMaterial, userKey, NativeBitwardenContentFormat.OCTET_STREAM),
        type = SendTypeEntity.Item,
        name = codec.seal(name.encodeToByteArray(), sendKey, NativeBitwardenContentFormat.UTF8),
        data = SendItemEntity(
            encryptionVersion = 1,
            data = JsonPrimitive(data),
            metadata = SendItemMetadataEntity(itemId = item.cipherId),
        ),
        accessCount = 0,
        revisionDate = revisionDate,
        deletionDate = revisionDate,
        disabled = false,
        authType = SendAuthTypeEntity.Email,
        emails = "recipient@example.com",
    )
}
