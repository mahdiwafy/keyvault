package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetPersistedNavItemsConfig

class GetPersistedNavItemsConfigImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetPersistedNavItemsConfig {
    private val sharedFlow = settingsReadRepository.getNavItemsConfig()

    override fun invoke() = sharedFlow
}
