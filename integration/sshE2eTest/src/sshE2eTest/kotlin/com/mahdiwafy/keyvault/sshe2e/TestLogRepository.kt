package com.mahdiwafy.keyvault.sshe2e

import com.mahdiwafy.keyvault.common.service.logging.LogLevel
import com.mahdiwafy.keyvault.common.service.logging.LogRepository

class TestLogRepository : LogRepository {
    override fun post(
        tag: String,
        message: String,
        level: LogLevel,
    ) {
        println("[${level.letter}] $tag: $message")
    }

    override suspend fun add(
        tag: String,
        message: String,
        level: LogLevel,
    ) {
        post(tag, message, level)
    }
}
