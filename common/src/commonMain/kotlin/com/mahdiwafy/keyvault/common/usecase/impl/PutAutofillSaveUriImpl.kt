package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.PutAutofillSaveUri
import com.mahdiwafy.keyvault.common.usecase.premium

class PutAutofillSaveUriImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
    private val getCanWrite: GetCanWrite,
) : PutAutofillSaveUri {
    override fun invoke(saveUri: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAutofillSaveUri(saveUri)
        .premium(
            getPurchased = getCanWrite,
        ) {
            // Enabling a save request feature requires write access.
            @Suppress("UnnecessaryVariable")
            val needsPremium = saveUri
            needsPremium
        }
}
