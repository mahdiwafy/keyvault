package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverRefreshInterval
import kotlin.time.Duration

class PutGpgKeyserverRefreshIntervalImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgKeyserverRefreshInterval {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setGpgKeyserverRefreshInterval(duration)
}
