package com.mahdiwafy.keyvault.common.service.sshagent.impl

import com.mahdiwafy.keyvault.common.service.agent.AgentStatusService
import com.mahdiwafy.keyvault.common.service.agent.impl.AgentStatusServiceImpl
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentStatusService

class SshAgentStatusServiceImpl :
    SshAgentStatusService,
    AgentStatusService by AgentStatusServiceImpl()
