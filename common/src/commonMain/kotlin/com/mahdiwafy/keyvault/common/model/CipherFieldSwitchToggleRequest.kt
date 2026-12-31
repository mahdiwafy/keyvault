package com.mahdiwafy.keyvault.common.model

data class CipherFieldSwitchToggleRequest(
    val fieldIndex: Int,
    val fieldName: String?,
    val value: Boolean,
)
