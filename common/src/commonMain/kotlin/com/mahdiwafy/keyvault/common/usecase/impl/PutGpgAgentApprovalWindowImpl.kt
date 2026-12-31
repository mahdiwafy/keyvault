package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentApprovalWindow
import kotlin.time.Duration

class PutGpgAgentApprovalWindowImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgAgentApprovalWindow {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setGpgAgentApprovalWindow(duration)
}
