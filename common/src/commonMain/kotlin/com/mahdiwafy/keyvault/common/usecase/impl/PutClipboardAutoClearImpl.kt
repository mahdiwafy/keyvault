package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutClipboardAutoClear
import kotlin.time.Duration

class PutClipboardAutoClearImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutClipboardAutoClear {
    override fun invoke(duration: Duration?): IO<Unit> = settingsReadWriteRepository
        .setClipboardClearDelay(duration)
}
