package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalTimeout

class GetGpgAgentApprovalTimeoutImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgAgentApprovalTimeout {
    private val sharedFlow = settingsReadRepository.getGpgAgentApprovalTimeout()

    override fun invoke() = sharedFlow
}
