package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillSaveUri

class PutAutofillSaveUriImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillSaveUri {
    override fun invoke(saveUri: Boolean): IO<Unit> =
        settingsReadWriteRepository.setAutofillSaveUri(saveUri)
}
