package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCheckPinPasswords
import kotlinx.coroutines.flow.distinctUntilChanged

class GetCheckPinPasswordsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCheckPinPasswords {
    private val sharedFlow = settingsReadRepository.getCheckPinPasswords()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
