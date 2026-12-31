package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetMinimizeOnCopy

class GetMinimizeOnCopyImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetMinimizeOnCopy {
    private val sharedFlow = settingsReadRepository.getMinimizeOnCopy()

    override fun invoke() = sharedFlow
}
