package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCliApprovalTimeout
import kotlin.time.Duration

class PutCliApprovalTimeoutImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCliApprovalTimeout {
    override fun invoke(duration: Duration) = settingsReadWriteRepository
        .setCliApprovalTimeout(duration)
}
