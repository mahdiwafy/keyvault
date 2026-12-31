package com.mahdiwafy.keyvault.provider.bitwarden.entity.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CipherBulkShareRequest(
    @SerialName("collectionIds")
    val collectionIds: List<String>,
    @SerialName("ciphers")
    val ciphers: List<CipherRequest>,
)
