package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalCachePolicy

class GetGpgAgentApprovalCachePolicyImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGpgAgentApprovalCachePolicy {
    override val approvalCacheConfig = settingsReadRepository
        .getGpgAgentApprovalCacheConfig()

    private val sharedFlow = settingsReadRepository.getGpgAgentApprovalCachePolicy()

    override fun invoke() = sharedFlow
}
