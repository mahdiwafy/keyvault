package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgent
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgAgentImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgAgent {
    private val sharedFlow = settingsReadRepository.getGpgAgent()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
