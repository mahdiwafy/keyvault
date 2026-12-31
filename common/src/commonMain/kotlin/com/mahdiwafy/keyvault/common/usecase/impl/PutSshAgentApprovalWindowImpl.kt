package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentApprovalWindow
import kotlin.time.Duration

class PutSshAgentApprovalWindowImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutSshAgentApprovalWindow {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setSshAgentApprovalWindow(duration)
}
