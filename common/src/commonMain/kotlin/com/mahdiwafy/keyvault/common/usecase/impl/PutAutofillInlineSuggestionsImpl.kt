package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository

class PutAutofillInlineSuggestionsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : com.mahdiwafy.keyvault.common.usecase.PutAutofillInlineSuggestions {
    override fun invoke(inlineSuggestions: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAutofillInlineSuggestions(inlineSuggestions)
}
