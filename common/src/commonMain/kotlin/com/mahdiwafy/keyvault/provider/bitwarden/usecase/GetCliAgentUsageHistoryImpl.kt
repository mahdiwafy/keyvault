package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.CliAgentUsageHistoryRepository
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryMode
import com.mahdiwafy.keyvault.common.model.DCliAgentUsageHistory
import com.mahdiwafy.keyvault.common.usecase.GetCliAgentUsageHistory
import kotlinx.coroutines.flow.Flow

class GetCliAgentUsageHistoryImpl(
    private val cliAgentUsageHistoryRepository: CliAgentUsageHistoryRepository,
) : GetCliAgentUsageHistory {
    override fun invoke(
        mode: CliAgentUsageHistoryMode,
    ): Flow<List<DCliAgentUsageHistory>> = when (mode) {
        is CliAgentUsageHistoryMode.Recent -> cliAgentUsageHistoryRepository.getRecent(mode.client)
        is CliAgentUsageHistoryMode.Cipher -> cliAgentUsageHistoryRepository.getByCipherId(mode.cipherId)
    }
}
