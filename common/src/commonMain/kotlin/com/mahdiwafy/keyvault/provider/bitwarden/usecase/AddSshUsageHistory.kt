package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.SshUsageHistoryRepository
import com.mahdiwafy.keyvault.common.model.AddSshUsageHistoryRequest
import com.mahdiwafy.keyvault.common.model.DSshUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddSshUsageHistory

class AddSshUsageHistoryImpl(
    private val sshUsageHistoryRepository: SshUsageHistoryRepository,
) : AddSshUsageHistory {
    override fun invoke(request: AddSshUsageHistoryRequest) = kotlin.run {
        val model = DSshUsageHistory(
            cipherId = request.cipherId,
            sessionId = request.sessionId,
            caller = request.caller,
            request = request.request,
            response = request.response,
            fingerprint = request.fingerprint,
            instant = request.instant,
            eventId = request.eventId,
        )
        sshUsageHistoryRepository.put(model)
    }
}
