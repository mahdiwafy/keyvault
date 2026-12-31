package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionApprovalWindow
import kotlin.time.Duration

class PutBrowserExtensionApprovalWindowImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutBrowserExtensionApprovalWindow {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setBrowserExtensionApprovalWindow(duration)
}
