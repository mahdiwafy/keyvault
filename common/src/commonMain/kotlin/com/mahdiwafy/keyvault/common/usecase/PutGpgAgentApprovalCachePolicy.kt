package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCachePolicy

interface PutGpgAgentApprovalCachePolicy : (AgentApprovalCachePolicy) -> IO<Unit>
