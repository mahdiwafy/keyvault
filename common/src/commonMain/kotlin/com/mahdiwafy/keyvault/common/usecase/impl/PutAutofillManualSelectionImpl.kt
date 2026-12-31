package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillManualSelection

class PutAutofillManualSelectionImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillManualSelection {
    override fun invoke(manualSelection: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAutofillManualSelection(manualSelection)
}
