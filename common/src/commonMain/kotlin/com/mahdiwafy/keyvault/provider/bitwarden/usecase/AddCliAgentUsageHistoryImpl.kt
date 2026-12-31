package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.CliAgentUsageHistoryRepository
import com.mahdiwafy.keyvault.common.model.AddCliAgentUsageHistoryRequest
import com.mahdiwafy.keyvault.common.model.DCliAgentUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddCliAgentUsageHistory

class AddCliAgentUsageHistoryImpl(
    private val cliAgentUsageHistoryRepository: CliAgentUsageHistoryRepository,
) : AddCliAgentUsageHistory {
    override fun invoke(request: AddCliAgentUsageHistoryRequest) = kotlin.run {
        val model = DCliAgentUsageHistory(
            cipherId = request.cipherId,
            sessionId = request.sessionId,
            client = request.client,
            caller = request.caller,
            clientName = request.clientName,
            request = request.request,
            response = request.response,
            errorCode = request.errorCode,
            command = request.command,
            path = request.path,
            clientId = request.clientId,
            details = request.details,
            instant = request.instant,
            eventId = request.eventId,
        )
        cliAgentUsageHistoryRepository.put(model)
    }
}
