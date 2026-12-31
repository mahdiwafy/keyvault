package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverLastRefresh
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgKeyserverLastRefreshImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgKeyserverLastRefresh {
    private val sharedFlow = settingsReadRepository.getGpgKeyserverLastRefresh()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
