package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutEnvironmentsMcpApprovalTimeout
import kotlin.time.Duration

class PutEnvironmentsMcpApprovalTimeoutImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutEnvironmentsMcpApprovalTimeout {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setEnvironmentsMcpApprovalTimeout(duration)
}
