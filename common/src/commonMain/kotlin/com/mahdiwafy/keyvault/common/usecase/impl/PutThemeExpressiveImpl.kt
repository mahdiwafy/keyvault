package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutThemeExpressive

class PutThemeExpressiveImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutThemeExpressive {
    override fun invoke(expressive: Boolean): IO<Unit> = settingsReadWriteRepository
        .setThemeM3Expressive(expressive)
}
