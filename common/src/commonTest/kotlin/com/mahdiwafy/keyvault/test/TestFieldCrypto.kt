package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.nativecrypto.NativeBitwardenContentFormat
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.FieldCrypto

/**
 * Creates a [FieldCrypto] that maps every value with [transform], so a test
 * sees which members a model encrypts without real crypto.
 */
internal fun testFieldCrypto(
    transform: (String) -> String,
): FieldCrypto = object : FieldCrypto {
    override fun transformString(value: String): String = transform(value)

    override fun transformBase64(
        value: String,
        contentFormat: NativeBitwardenContentFormat,
    ): String = transform(value)
}

/** A [FieldCrypto] that leaves every value as it is. */
internal val identityFieldCrypto: FieldCrypto = testFieldCrypto { it }
