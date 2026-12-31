package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGeneratorHistoryRetention
import kotlin.time.Duration

class PutGeneratorHistoryRetentionImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGeneratorHistoryRetention {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setGeneratorHistoryRetention(duration)
}
