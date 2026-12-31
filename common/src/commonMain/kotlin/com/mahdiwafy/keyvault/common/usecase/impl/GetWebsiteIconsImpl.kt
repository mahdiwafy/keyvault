package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetWebsiteIcons
import kotlinx.coroutines.flow.distinctUntilChanged

class GetWebsiteIconsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetWebsiteIcons {
    private val sharedFlow = settingsReadRepository.getWebsiteIcons()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
