package com.mahdiwafy.keyvault.common.service.agent

import com.mahdiwafy.keyvault.common.model.AgentStatus
import kotlinx.coroutines.flow.Flow

interface AgentStatusService {
    fun getStatus(): Flow<AgentStatus>

    fun set(status: AgentStatus)
}
