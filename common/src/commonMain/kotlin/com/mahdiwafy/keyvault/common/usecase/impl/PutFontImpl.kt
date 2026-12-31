package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AppFont
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutFont

class PutFontImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutFont {
    override fun invoke(font: AppFont?): IO<Unit> = settingsReadWriteRepository
        .setFont(font)
}
