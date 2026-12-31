package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentFilter
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgAgentFilterImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgAgentFilter {
    private val sharedFlow = settingsReadRepository.getGpgAgentFilter()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
