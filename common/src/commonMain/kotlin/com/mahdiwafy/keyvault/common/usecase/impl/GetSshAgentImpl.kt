package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetSshAgent
import kotlinx.coroutines.flow.distinctUntilChanged

class GetSshAgentImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetSshAgent {
    private val sharedFlow = settingsReadRepository.getSshAgent()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
