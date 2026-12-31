package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedPasswords
import kotlinx.coroutines.flow.distinctUntilChanged

class GetCheckPwnedPasswordsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCheckPwnedPasswords {
    private val sharedFlow = settingsReadRepository.getCheckPwnedPasswords()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
