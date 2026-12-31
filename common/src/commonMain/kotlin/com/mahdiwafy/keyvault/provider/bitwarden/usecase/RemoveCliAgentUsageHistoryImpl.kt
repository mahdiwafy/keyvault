package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.CliAgentUsageHistoryRepository
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryClient
import com.mahdiwafy.keyvault.common.usecase.RemoveCliAgentUsageHistory

class RemoveCliAgentUsageHistoryImpl(
    private val cliAgentUsageHistoryRepository: CliAgentUsageHistoryRepository,
) : RemoveCliAgentUsageHistory {
    override fun invoke(
        client: CliAgentUsageHistoryClient,
    ): IO<Unit> = cliAgentUsageHistoryRepository.removeByClient(client)
}
