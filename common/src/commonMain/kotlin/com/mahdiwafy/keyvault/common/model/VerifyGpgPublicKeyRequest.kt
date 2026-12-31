package com.mahdiwafy.keyvault.common.model

data class VerifyGpgPublicKeyRequest(
    val cipherId: String,
    val accountId: String,
)
