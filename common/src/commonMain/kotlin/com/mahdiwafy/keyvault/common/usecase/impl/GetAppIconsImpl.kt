package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAppIcons
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAppIconsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAppIcons {
    private val sharedFlow = settingsReadRepository.getAppIcons()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
