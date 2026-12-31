package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetStartInBackground
import kotlinx.coroutines.flow.distinctUntilChanged

class GetStartInBackgroundImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetStartInBackground {
    private val sharedFlow = settingsReadRepository.getStartInBackground()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
