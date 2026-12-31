package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetEnvironmentsMcpApprovalWindow

class GetEnvironmentsMcpApprovalWindowImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetEnvironmentsMcpApprovalWindow {
    private val sharedFlow = settingsReadRepository.getEnvironmentsMcpApprovalWindow()

    override fun invoke() = sharedFlow
}
