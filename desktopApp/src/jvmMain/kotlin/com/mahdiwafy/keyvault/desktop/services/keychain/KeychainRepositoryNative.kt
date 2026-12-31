package com.mahdiwafy.keyvault.desktop.services.keychain

import com.mahdiwafy.keyvault.autotype.keychainAddPassword
import com.mahdiwafy.keyvault.autotype.keychainContainsPassword
import com.mahdiwafy.keyvault.autotype.keychainDeletePassword
import com.mahdiwafy.keyvault.autotype.keychainGetPassword
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.keychain.KeychainRepository

class KeychainRepositoryNative : KeychainRepository {

    override fun put(
        id: String,
        password: String,
        requireUserPresence: Boolean,
    ): IO<Unit> = ioEffect {
        keychainAddPassword(
            id = id,
            password = password,
        )
    }

    override fun get(id: String): IO<String> = ioEffect {
        keychainGetPassword(id = id)
    }

    override fun delete(id: String): IO<Boolean> = ioEffect {
        keychainDeletePassword(id = id)
    }

    override fun contains(id: String): IO<Boolean> = ioEffect {
        keychainContainsPassword(id = id)
    }
}
