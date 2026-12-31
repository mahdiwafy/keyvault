package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutKeepScreenOn

class PutKeepScreenOnImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutKeepScreenOn {
    override fun invoke(keepScreenOn: Boolean): IO<Unit> = settingsReadWriteRepository
        .setKeepScreenOn(keepScreenOn)
}
