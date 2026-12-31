package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateLevel
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAppUpdateLevelImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAppUpdateLevel {
    private val sharedFlow = settingsReadRepository.getAppUpdateLevel()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
