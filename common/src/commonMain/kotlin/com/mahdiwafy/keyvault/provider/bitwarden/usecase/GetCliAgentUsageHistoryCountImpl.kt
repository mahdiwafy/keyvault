package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.CliAgentUsageHistoryRepository
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryClient
import com.mahdiwafy.keyvault.common.usecase.GetCliAgentUsageHistoryCount
import kotlinx.coroutines.flow.Flow

class GetCliAgentUsageHistoryCountImpl(
    private val cliAgentUsageHistoryRepository: CliAgentUsageHistoryRepository,
) : GetCliAgentUsageHistoryCount {
    override fun invoke(
        client: CliAgentUsageHistoryClient,
    ): Flow<Long> = cliAgentUsageHistoryRepository.getCount(client)
}
