package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionApprovalWindow

class GetBrowserExtensionApprovalWindowImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetBrowserExtensionApprovalWindow {
    private val sharedFlow = settingsReadRepository.getBrowserExtensionApprovalWindow()

    override fun invoke() = sharedFlow
}
