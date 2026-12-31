package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAppUpdateDelay
import kotlin.time.Duration

class PutAppUpdateDelayImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAppUpdateDelay {
    override fun invoke(duration: Duration): IO<Unit> = settingsReadWriteRepository
        .setAppUpdateDelay(duration)
}
