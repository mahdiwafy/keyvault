package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutStartInBackground

class PutStartInBackgroundImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutStartInBackground {
    override fun invoke(startInBackground: Boolean): IO<Unit> = settingsReadWriteRepository
        .setStartInBackground(startInBackground)
}
