package com.mahdiwafy.keyvault.common.model

import arrow.core.Either

sealed interface PureYubiKeyAuthPrompt

data class YubiKeyAuthPrompt(
    val slot: Int,
    val challenge: ByteArray,
    val onComplete: (Either<Throwable, ByteArray>) -> Unit,
    val automatic: Boolean = false,
) : PureYubiKeyAuthPrompt
