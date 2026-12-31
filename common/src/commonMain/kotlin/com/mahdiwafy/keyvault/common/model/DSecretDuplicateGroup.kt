package com.mahdiwafy.keyvault.common.model

data class DSecretDuplicateGroup(
    val id: String,
    val accuracy: Float,
    val summary: String?,
    val ciphers: List<DSecret>,
)
