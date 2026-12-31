package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.service.text.Base32Service
import org.apache.commons.codec.binary.Base32

class Base32ServiceJvm : Base32Service {
    private val delegate = Base32()

    override fun encode(bytes: ByteArray): ByteArray = delegate.encode(bytes)

    override fun decode(bytes: ByteArray): ByteArray = delegate.decode(bytes)
}
