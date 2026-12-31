package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutDebugScreenDelay

class PutDebugScreenDelayImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutDebugScreenDelay {
    override fun invoke(screenDelay: Boolean): IO<Unit> = settingsReadWriteRepository
        .setDebugScreenDelay(screenDelay)
}
