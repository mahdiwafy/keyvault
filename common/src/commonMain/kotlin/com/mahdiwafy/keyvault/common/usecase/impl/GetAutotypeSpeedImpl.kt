package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutotypeSpeed
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutotypeSpeedImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutotypeSpeed {
    private val sharedFlow = settingsReadRepository.getAutotypeSpeed()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
