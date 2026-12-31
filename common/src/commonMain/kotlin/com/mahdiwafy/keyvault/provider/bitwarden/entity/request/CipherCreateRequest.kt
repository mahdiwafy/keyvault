package com.mahdiwafy.keyvault.provider.bitwarden.entity.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CipherCreateRequest(
    @SerialName("cipher")
    val cipher: CipherRequest,
    @SerialName("collectionIds")
    val collectionIds: Set<String>,
)
