package com.mahdiwafy.keyvault.provider.bitwarden.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
data class LoginUriEntity(
    @JsonNames("uri")
    @SerialName("Uri")
    val uri: String? = null,
    @JsonNames("uriChecksum")
    @SerialName("UriChecksum")
    val uriChecksum: String? = null,
    @JsonNames("match")
    @SerialName("Match")
    val match: UriMatchTypeEntity? = null,
)
