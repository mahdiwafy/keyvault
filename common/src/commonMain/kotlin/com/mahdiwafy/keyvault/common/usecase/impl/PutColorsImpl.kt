package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AppColors
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutColors

class PutColorsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutColors {
    override fun invoke(colors: AppColors?): IO<Unit> = settingsReadWriteRepository
        .setColors(colors)
}
