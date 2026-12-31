package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentApprovalCachePolicy

class PutSshAgentApprovalCachePolicyImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutSshAgentApprovalCachePolicy {
    override fun invoke(policy: AgentApprovalCachePolicy) = settingsReadWriteRepository
        .setSshAgentApprovalCachePolicy(policy)
}
