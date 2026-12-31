package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverConfig
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgKeyserverConfigImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgKeyserverConfig {
    private val sharedFlow = settingsReadRepository.getGpgKeyserverConfig()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
