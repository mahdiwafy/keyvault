package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverAutoRefresh
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgKeyserverAutoRefreshImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgKeyserverAutoRefresh {
    private val sharedFlow = settingsReadRepository.getGpgKeyserverAutoRefresh()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
