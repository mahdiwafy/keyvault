package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillInlineSuggestions
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillInlineSuggestionsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutofillInlineSuggestions {
    private val sharedFlow = settingsReadRepository.getAutofillInlineSuggestions()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
