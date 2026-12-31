package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.common.service.logging.LogLevel
import kotlin.time.Instant

data class Log(
    val tag: String,
    val message: String,
    val level: LogLevel,
    val createdAt: Instant,
)
