package com.mahdiwafy.keyvault.common.exception.crypto

import com.mahdiwafy.keyvault.common.exception.Readable
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

class BiometricKeyEncryptException(
    e: Throwable,
) : RuntimeException("Failed to encrypt the biometric key", e), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_failed_encrypt_biometric_key)

    override val text: TextHolder?
        get() = cause?.message?.let(TextHolder::Value)
}
