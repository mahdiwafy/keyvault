package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverRefreshInterval
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgKeyserverRefreshIntervalImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgKeyserverRefreshInterval {
    private val sharedFlow = settingsReadRepository.getGpgKeyserverRefreshInterval()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
