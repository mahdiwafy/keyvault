package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentApprovalTimeout
import kotlin.time.Duration

class PutSshAgentApprovalTimeoutImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutSshAgentApprovalTimeout {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setSshAgentApprovalTimeout(duration)
}
