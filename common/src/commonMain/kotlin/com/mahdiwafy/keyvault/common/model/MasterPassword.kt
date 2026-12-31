package com.mahdiwafy.keyvault.common.model

import kotlin.jvm.JvmInline

@JvmInline
value class MasterPassword(
    val byteArray: ByteArray,
) {
    companion object {
        fun of(
            password: String,
        ) = MasterPassword(
            byteArray = password
                .trim()
                .encodeToByteArray(),
        )
    }
}
