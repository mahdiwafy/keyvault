package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetDebugScreenDelay
import kotlinx.coroutines.flow.distinctUntilChanged

class GetDebugScreenDelayImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetDebugScreenDelay {
    private val sharedFlow = settingsReadRepository.getDebugScreenDelay()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
