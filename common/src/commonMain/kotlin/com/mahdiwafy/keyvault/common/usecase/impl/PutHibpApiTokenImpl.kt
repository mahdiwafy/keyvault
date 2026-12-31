package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.VaultSettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutHibpApiToken

class PutHibpApiTokenImpl(
    private val vaultSettingsReadWriteRepository: VaultSettingsReadWriteRepository,
) : PutHibpApiToken {
    override fun invoke(token: String?): IO<Unit> =
        vaultSettingsReadWriteRepository.setHibpApiToken(token)
}
