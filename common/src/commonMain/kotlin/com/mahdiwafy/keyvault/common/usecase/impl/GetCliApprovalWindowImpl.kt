package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCliApprovalWindow

class GetCliApprovalWindowImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCliApprovalWindow {
    private val sharedFlow = settingsReadRepository.getCliApprovalWindow()

    override fun invoke() = sharedFlow
}
