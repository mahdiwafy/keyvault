package com.mahdiwafy.keyvault.common.model

data class CheckPasswordLeakRequest(
    val password: String,
    val cache: Boolean = true,
)
