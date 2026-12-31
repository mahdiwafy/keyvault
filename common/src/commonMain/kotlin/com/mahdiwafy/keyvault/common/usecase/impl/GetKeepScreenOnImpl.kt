package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetKeepScreenOn
import kotlinx.coroutines.flow.distinctUntilChanged

class GetKeepScreenOnImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetKeepScreenOn {
    private val sharedFlow = settingsReadRepository.getKeepScreenOn()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
