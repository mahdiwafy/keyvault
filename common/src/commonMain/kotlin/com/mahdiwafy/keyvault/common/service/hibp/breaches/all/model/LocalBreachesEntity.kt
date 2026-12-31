package com.mahdiwafy.keyvault.common.service.hibp.breaches.all.model

import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup
import kotlin.time.Instant
import kotlinx.serialization.Serializable

@Serializable
data class LocalBreachesEntity(
    val updatedAt: Instant,
    val model: HibpBreachGroup,
)
