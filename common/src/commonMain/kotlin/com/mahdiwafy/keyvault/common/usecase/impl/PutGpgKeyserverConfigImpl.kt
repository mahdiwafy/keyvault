package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.GpgKeyserverConfig
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverConfig

class PutGpgKeyserverConfigImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgKeyserverConfig {
    override fun invoke(config: GpgKeyserverConfig): IO<Unit> = settingsReadWriteRepository
        .setGpgKeyserverConfig(config)
}
