package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionApprovalTimeout
import kotlin.time.Duration

class PutBrowserExtensionApprovalTimeoutImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutBrowserExtensionApprovalTimeout {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setBrowserExtensionApprovalTimeout(duration)
}
