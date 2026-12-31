package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalTimeout

class GetSshAgentApprovalTimeoutImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetSshAgentApprovalTimeout {
    private val sharedFlow = settingsReadRepository.getSshAgentApprovalTimeout()

    override fun invoke() = sharedFlow
}
