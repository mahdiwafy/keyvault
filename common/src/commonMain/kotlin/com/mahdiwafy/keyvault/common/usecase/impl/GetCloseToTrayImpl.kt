package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCloseToTray
import kotlinx.coroutines.flow.distinctUntilChanged

class GetCloseToTrayImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCloseToTray {
    private val sharedFlow = settingsReadRepository.getCloseToTray()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
