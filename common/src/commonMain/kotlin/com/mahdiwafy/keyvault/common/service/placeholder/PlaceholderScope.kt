package com.mahdiwafy.keyvault.common.service.placeholder

import com.mahdiwafy.keyvault.common.model.DSecret
import kotlin.time.Instant

data class PlaceholderScope(
    val now: Instant,
    val cipher: DSecret,
    val url: String? = null,
)
