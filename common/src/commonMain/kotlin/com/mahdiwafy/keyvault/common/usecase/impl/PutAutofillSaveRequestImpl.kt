package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.PutAutofillSaveRequest
import com.mahdiwafy.keyvault.common.usecase.premium

class PutAutofillSaveRequestImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
    private val getCanWrite: GetCanWrite,
) : PutAutofillSaveRequest {
    override fun invoke(saveRequest: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAutofillSaveRequest(saveRequest)
        .premium(
            getPurchased = getCanWrite,
        ) {
            // Enabling a save request feature requires write access.
            @Suppress("UnnecessaryVariable")
            val needsPremium = saveRequest
            needsPremium
        }
}
