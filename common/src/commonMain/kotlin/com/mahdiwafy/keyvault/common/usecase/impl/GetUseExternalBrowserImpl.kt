package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetUseExternalBrowser
import kotlinx.coroutines.flow.distinctUntilChanged

class GetUseExternalBrowserImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetUseExternalBrowser {
    private val sharedFlow = settingsReadRepository.getUseExternalBrowser()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
