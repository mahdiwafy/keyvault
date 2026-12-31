package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AgentStatus
import kotlinx.coroutines.flow.Flow

interface GetGpgAgentStatus : () -> Flow<AgentStatus>
