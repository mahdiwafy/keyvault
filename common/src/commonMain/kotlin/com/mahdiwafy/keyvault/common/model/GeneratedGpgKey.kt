package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentKeyMetadata
import com.mahdiwafy.keyvault.common.service.gpgagent.canEditGpgCertificate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeneratedGpgKey(
    @SerialName("privateKeyArmored")
    val privateKeyArmored: String,
    @SerialName("publicKeyArmored")
    val publicKeyArmored: String,
    @SerialName("fingerprint")
    val fingerprint: String,
    @SerialName("metadata")
    val metadata: GpgAgentKeyMetadata?,
    @SerialName("userId")
    val userId: String,
    @SerialName("typeLabel")
    val typeLabel: String,
)

val GeneratedGpgKey.canEditCertificate: Boolean
    get() = canEditGpgCertificate(privateKeyArmored, fingerprint, metadata)
