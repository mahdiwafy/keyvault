package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentBookmarksConfig

class GetSshAgentBookmarksConfigImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetSshAgentBookmarksConfig {
    private val sharedFlow = settingsReadRepository.getSshAgentBookmarksConfig()

    override fun invoke() = sharedFlow
}
