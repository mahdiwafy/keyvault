package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalWindow
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgAgentApprovalWindowImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgAgentApprovalWindow {
    private val sharedFlow = settingsReadRepository.getGpgAgentApprovalWindow()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
