package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalWindow

class GetSshAgentApprovalWindowImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetSshAgentApprovalWindow {
    private val sharedFlow = settingsReadRepository.getSshAgentApprovalWindow()

    override fun invoke() = sharedFlow
}
