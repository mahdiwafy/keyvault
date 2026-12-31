package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentApprovalCachePolicy

class PutGpgAgentApprovalCachePolicyImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgAgentApprovalCachePolicy {
    override fun invoke(policy: AgentApprovalCachePolicy) = settingsReadWriteRepository
        .setGpgAgentApprovalCachePolicy(policy)
}
