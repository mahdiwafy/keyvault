package com.mahdiwafy.keyvault.common.service.export.entity

import kotlinx.serialization.Serializable

@Serializable
data class OrganizationExportEntity(
    val id: String,
    val name: String,
)
