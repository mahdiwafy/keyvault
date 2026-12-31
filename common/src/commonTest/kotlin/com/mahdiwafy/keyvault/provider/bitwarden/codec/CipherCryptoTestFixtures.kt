package com.mahdiwafy.keyvault.provider.bitwarden.codec

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.FieldCrypto
import com.mahdiwafy.keyvault.keyvault.test.identityFieldCrypto

// The GPG chunk wire format is spelled out here on purpose, independently
// of the production constants, so that a format change breaks the tests.
internal fun gpgField(
    name: String,
    value: String,
    type: BitwardenCipher.Field.Type,
) = BitwardenCipher.Field(
    name = name,
    value = value,
    type = type,
)

internal fun gpgChunkPrefix(baseName: String) = "$baseName.v1."

internal fun gpgChunkPartPrefix(baseName: String) = gpgChunkPrefix(baseName) + "part."

internal fun gpgChunkPartName(
    baseName: String,
    index: Int,
) = gpgChunkPartPrefix(baseName) + index

internal fun gpgChunkHashName(baseName: String) = gpgChunkPrefix(baseName) + "sha256"

internal const val GPG_CHUNK_BYTES = 3_500

internal const val GPG_FINGERPRINT = "0123456789ABCDEF0123456789ABCDEF01234567"

internal val identityEncrypt: FieldCrypto = identityFieldCrypto

internal val identityDecrypt: FieldCrypto = identityFieldCrypto
