package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutUiScale

class PutUiScaleImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutUiScale {
    override fun invoke(uiScale: Float): IO<Unit> = settingsReadWriteRepository
        .setUiScale(uiScale)
}
