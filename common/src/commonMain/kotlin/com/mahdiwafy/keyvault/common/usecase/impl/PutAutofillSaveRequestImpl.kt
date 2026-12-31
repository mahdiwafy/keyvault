package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillSaveRequest

class PutAutofillSaveRequestImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillSaveRequest {
    override fun invoke(saveRequest: Boolean): IO<Unit> =
        settingsReadWriteRepository.setAutofillSaveRequest(saveRequest)
}
