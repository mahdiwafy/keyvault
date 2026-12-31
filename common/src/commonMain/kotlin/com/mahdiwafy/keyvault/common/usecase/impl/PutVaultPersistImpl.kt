package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutVaultPersist

class PutVaultPersistImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutVaultPersist {
    override fun invoke(enable: Boolean): IO<Unit> = settingsReadWriteRepository
        .setVaultPersist(enable)
}
