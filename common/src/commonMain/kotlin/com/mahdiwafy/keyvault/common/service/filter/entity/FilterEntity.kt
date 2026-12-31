package com.mahdiwafy.keyvault.common.service.filter.entity

import com.mahdiwafy.keyvault.common.model.DFilter
import kotlinx.serialization.Serializable

@Serializable
data class FilterEntity(
    val state: Map<String, Set<DFilter.Primitive>>,
)
