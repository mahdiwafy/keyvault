package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentApprovalTimeout
import kotlin.time.Duration

class PutGpgAgentApprovalTimeoutImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgAgentApprovalTimeout {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setGpgAgentApprovalTimeout(duration)
}
