package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AppTheme
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutTheme

class PutThemeImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutTheme {
    override fun invoke(theme: AppTheme?): IO<Unit> = settingsReadWriteRepository
        .setTheme(theme)
}
