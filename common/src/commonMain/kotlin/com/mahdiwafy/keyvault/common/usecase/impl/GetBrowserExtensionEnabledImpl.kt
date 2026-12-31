package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionEnabled
import kotlinx.coroutines.flow.distinctUntilChanged

class GetBrowserExtensionEnabledImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetBrowserExtensionEnabled {
    private val sharedFlow = settingsReadRepository.getBrowserExtensionEnabled()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
