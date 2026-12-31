package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentDisplayKeyNames

class GetSshAgentDisplayKeyNamesImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetSshAgentDisplayKeyNames {
    private val sharedFlow = settingsReadRepository.getSshAgentDisplayKeyNames()

    override fun invoke() = sharedFlow
}
