package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentDisplayKeyNames
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgAgentDisplayKeyNamesImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgAgentDisplayKeyNames {
    private val sharedFlow = settingsReadRepository.getGpgAgentDisplayKeyNames()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
