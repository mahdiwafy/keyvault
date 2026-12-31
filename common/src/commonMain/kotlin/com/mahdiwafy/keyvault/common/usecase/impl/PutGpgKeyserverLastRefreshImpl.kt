package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverLastRefresh
import kotlin.time.Instant

class PutGpgKeyserverLastRefreshImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgKeyserverLastRefresh {
    override fun invoke(instant: Instant?): IO<Unit> = settingsReadWriteRepository
        .setGpgKeyserverLastRefresh(instant)
}
