package com.mahdiwafy.keyvault.common.model

data class CheckPasswordSetLeakRequest(
    val passwords: Set<String>,
    val cache: Boolean = true,
)
