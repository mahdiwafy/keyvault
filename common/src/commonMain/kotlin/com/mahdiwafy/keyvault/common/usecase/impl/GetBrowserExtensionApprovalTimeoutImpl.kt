package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionApprovalTimeout

class GetBrowserExtensionApprovalTimeoutImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetBrowserExtensionApprovalTimeout {
    private val sharedFlow = settingsReadRepository.getBrowserExtensionApprovalTimeout()

    override fun invoke() = sharedFlow
}
