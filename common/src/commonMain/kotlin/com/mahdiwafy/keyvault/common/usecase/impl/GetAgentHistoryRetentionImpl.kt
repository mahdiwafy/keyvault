package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAgentHistoryRetention
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAgentHistoryRetentionImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAgentHistoryRetention {
    private val sharedFlow = settingsReadRepository.getAgentHistoryRetention()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
