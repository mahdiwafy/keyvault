package com.mahdiwafy.keyvault.common.service.logging.kotlin

import com.mahdiwafy.keyvault.common.service.logging.LogLevel
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryChild

class LogRepositoryKotlin : LogRepositoryChild {
    override suspend fun add(
        tag: String,
        message: String,
        level: LogLevel,
    ) {
        println("[${level.letter}]/$tag: $message")
    }
}
