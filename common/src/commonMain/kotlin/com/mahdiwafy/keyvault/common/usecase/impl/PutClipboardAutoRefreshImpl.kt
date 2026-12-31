package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutClipboardAutoRefresh
import kotlin.time.Duration

class PutClipboardAutoRefreshImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutClipboardAutoRefresh {
    override fun invoke(duration: Duration?): IO<Unit> = settingsReadWriteRepository
        .setClipboardUpdateDuration(duration)
}
