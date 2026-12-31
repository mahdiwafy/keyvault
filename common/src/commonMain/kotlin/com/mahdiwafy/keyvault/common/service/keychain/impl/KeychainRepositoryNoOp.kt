package com.mahdiwafy.keyvault.common.service.keychain.impl

import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.service.keychain.KeychainRepository

class KeychainRepositoryNoOp : KeychainRepository {
    override fun put(
        id: String,
        password: String,
        requireUserPresence: Boolean,
    ) = ioRaiseDefault()

    override fun get(id: String) = ioRaiseDefault()

    override fun delete(id: String) = ioRaiseDefault()

    override fun contains(id: String) = ioRaiseDefault()

    private fun ioRaiseDefault() = kotlin.run {
        val e = IllegalStateException("This platform does not have the keychain support!")
        ioRaise<Nothing>(e)
    }
}
