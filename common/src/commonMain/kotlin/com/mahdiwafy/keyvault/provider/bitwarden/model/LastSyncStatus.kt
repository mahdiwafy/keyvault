package com.mahdiwafy.keyvault.provider.bitwarden.model

import kotlin.time.Instant
import kotlinx.serialization.Serializable

@Serializable
data class LastSyncStatus(
    val accountId: String,
    val timestamp: Instant,
)
