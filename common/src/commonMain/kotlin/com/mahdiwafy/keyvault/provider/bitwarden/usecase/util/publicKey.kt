package com.mahdiwafy.keyvault.provider.bitwarden.usecase.util

import com.mahdiwafy.keyvault.nativecrypto.NativeCryptoPrimitives

fun pbk(privateKey: ByteArray): ByteArray =
    NativeCryptoPrimitives.rsaPublicKeySpkiFromPkcs8(privateKey)
