package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillManualSelection
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillManualSelectionImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutofillManualSelection {
    private val sharedFlow = settingsReadRepository.getAutofillManualSelection()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
