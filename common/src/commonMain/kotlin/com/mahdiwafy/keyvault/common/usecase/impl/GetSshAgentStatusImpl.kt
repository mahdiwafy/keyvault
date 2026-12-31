package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentStatusService
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentStatus
import kotlinx.coroutines.flow.distinctUntilChanged

class GetSshAgentStatusImpl(
    sshAgentStatusService: SshAgentStatusService,
) : GetSshAgentStatus {
    private val sharedFlow = sshAgentStatusService.getStatus()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
