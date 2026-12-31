package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalCachePolicy

class GetSshAgentApprovalCachePolicyImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetSshAgentApprovalCachePolicy {
    override val approvalCacheConfig = settingsReadRepository
        .getSshAgentApprovalCacheConfig()

    private val sharedFlow = settingsReadRepository.getSshAgentApprovalCachePolicy()

    override fun invoke() = sharedFlow
}
