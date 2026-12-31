package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentFilter
import kotlinx.coroutines.flow.distinctUntilChanged

class GetSshAgentFilterImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetSshAgentFilter {
    private val sharedFlow = settingsReadRepository.getSshAgentFilter()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}

