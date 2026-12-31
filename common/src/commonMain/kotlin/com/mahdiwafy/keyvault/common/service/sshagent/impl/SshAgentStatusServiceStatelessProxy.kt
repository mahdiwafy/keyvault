package com.mahdiwafy.keyvault.common.service.sshagent.impl

import com.mahdiwafy.keyvault.common.model.AgentStatus
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentStatusService
import com.mahdiwafy.keyvault.common.usecase.GetSshAgent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SshAgentStatusServiceStatelessProxy(
    private val getSshAgent: GetSshAgent,
) : SshAgentStatusService {
    override fun getStatus(): Flow<AgentStatus> = getSshAgent()
        .map { enabled ->
            if (enabled) {
                AgentStatus.Ready
            } else AgentStatus.Stopped
        }

    override fun set(status: AgentStatus) {
        // Do nothing
    }
}
