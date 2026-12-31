package com.mahdiwafy.keyvault.util.signalr.internal.model

import kotlinx.serialization.Serializable

@Serializable
internal data class HandshakeResponse(
    val error: String? = null,
)
