package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillKeyboardMoveToNextField
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillKeyboardMoveToNextFieldImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutofillKeyboardMoveToNextField {
    private val sharedFlow = settingsReadRepository.getAutofillKeyboardMoveToNextField()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
