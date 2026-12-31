package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCliApprovalTimeout

class GetCliApprovalTimeoutImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCliApprovalTimeout {
    private val sharedFlow = settingsReadRepository.getCliApprovalTimeout()

    override fun invoke() = sharedFlow
}
