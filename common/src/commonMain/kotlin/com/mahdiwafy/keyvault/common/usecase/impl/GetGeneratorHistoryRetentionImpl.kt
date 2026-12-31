package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGeneratorHistoryRetention
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGeneratorHistoryRetentionImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGeneratorHistoryRetention {
    private val sharedFlow = settingsReadRepository.getGeneratorHistoryRetention()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
