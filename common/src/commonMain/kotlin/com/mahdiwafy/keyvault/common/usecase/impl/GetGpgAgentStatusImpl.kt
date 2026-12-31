package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentStatusService
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentStatus
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGpgAgentStatusImpl(
    gpgAgentStatusService: GpgAgentStatusService,
) : GetGpgAgentStatus {
    private val sharedFlow = gpgAgentStatusService.getStatus()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
