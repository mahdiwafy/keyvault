package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.platform.LeContext

data class Product(
    val id: String,
    val title: String,
    val description: String?,
    val price: String,
    val status: Status,
    val purchase: (LeContext) -> Unit,
) {
    sealed interface Status {
        data object Inactive : Status

        data object Active : Status
    }
}
