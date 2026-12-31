package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateDelay
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAppUpdateDelayImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAppUpdateDelay {
    private val sharedFlow = settingsReadRepository.getAppUpdateDelay()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
