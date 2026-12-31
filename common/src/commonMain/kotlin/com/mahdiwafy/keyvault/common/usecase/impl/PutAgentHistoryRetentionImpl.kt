package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAgentHistoryRetention
import kotlin.time.Duration

class PutAgentHistoryRetentionImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAgentHistoryRetention {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setAgentHistoryRetention(duration)
}
