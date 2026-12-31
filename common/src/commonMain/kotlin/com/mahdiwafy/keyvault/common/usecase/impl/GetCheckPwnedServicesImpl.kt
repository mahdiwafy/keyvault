package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedServices
import kotlinx.coroutines.flow.distinctUntilChanged

class GetCheckPwnedServicesImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCheckPwnedServices {
    private val sharedFlow = settingsReadRepository.getCheckPwnedServices()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
