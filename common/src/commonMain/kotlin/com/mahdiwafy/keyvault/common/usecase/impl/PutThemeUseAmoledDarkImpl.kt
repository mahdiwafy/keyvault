package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutThemeUseAmoledDark

class PutThemeUseAmoledDarkImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutThemeUseAmoledDark {
    override fun invoke(useAmoledDark: Boolean): IO<Unit> = settingsReadWriteRepository
        .setThemeUseAmoledDark(useAmoledDark)
}
