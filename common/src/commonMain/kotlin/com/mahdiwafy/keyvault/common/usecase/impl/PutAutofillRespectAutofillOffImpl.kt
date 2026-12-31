package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillRespectAutofillOff

class PutAutofillRespectAutofillOffImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillRespectAutofillOff {
    override fun invoke(respectAutofillOff: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAutofillRespectAutofillOff(respectAutofillOff)
}
