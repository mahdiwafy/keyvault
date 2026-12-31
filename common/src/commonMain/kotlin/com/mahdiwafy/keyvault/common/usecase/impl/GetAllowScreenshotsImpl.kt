package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAllowScreenshots
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAllowScreenshotsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAllowScreenshots {
    private val sharedFlow = settingsReadRepository.getAllowScreenshots()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
