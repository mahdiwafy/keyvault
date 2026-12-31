package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetUiScale

class GetUiScaleImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetUiScale {
    private val sharedFlow = settingsReadRepository.getUiScale()

    override fun invoke() = sharedFlow
}
