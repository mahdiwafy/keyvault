package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsMcpApprovalTimeout

class GetEnvironmentsMcpApprovalTimeoutImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetEnvironmentsMcpApprovalTimeout {
    private val sharedFlow = settingsReadRepository.getEnvironmentsMcpApprovalTimeout()

    override fun invoke() = sharedFlow
}
