package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutLocale

class PutLocaleImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutLocale {
    override fun invoke(locale: String?): IO<Unit> = settingsReadWriteRepository
        .setLocale(locale)
}
