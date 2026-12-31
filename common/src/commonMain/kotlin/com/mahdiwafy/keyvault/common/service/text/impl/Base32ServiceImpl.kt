package com.mahdiwafy.keyvault.common.service.text.impl

import com.mahdiwafy.keyvault.common.service.text.Base32Service
import com.mahdiwafy.keyvault.util.encoding.Base32

class Base32ServiceImpl : Base32Service {
    override fun encode(bytes: ByteArray): ByteArray =
        Base32.encode(bytes, padded = true).encodeToByteArray()

    override fun decode(bytes: ByteArray): ByteArray {
        val text = bytes.decodeToString()
            .uppercase()
            .filterNot { it == '=' || it.isWhitespace() || it == '-' }
        return requireNotNull(Base32.decodeOrNull(text, checkTrailingBits = false)) {
            "Invalid Base32 character: ${text.first { it !in Base32.UPPER_CASE }}"
        }
    }
}
