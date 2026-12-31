package com.mahdiwafy.keyvault.common.service.gpgagent.impl

import com.mahdiwafy.keyvault.common.service.agent.AgentStatusService
import com.mahdiwafy.keyvault.common.service.agent.impl.AgentStatusServiceImpl
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentStatusService

class GpgAgentStatusServiceImpl :
    GpgAgentStatusService,
    AgentStatusService by AgentStatusServiceImpl()
