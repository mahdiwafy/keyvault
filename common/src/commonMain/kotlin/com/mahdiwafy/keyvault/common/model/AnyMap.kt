package com.mahdiwafy.keyvault.common.model

data class AnyMap(
    val value: Map<String, Any?>,
) : Map<String, Any?> by value
