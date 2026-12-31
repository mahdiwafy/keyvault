package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.NavItemsConfig
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutNavItemsConfig

class PutNavItemsConfigImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutNavItemsConfig {
    override fun invoke(config: NavItemsConfig?): IO<Unit> = settingsReadWriteRepository
        .setNavItemsConfig(config)
}
