package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.GpgUsageHistoryRepository
import com.mahdiwafy.keyvault.common.model.AddGpgUsageHistoryRequest
import com.mahdiwafy.keyvault.common.model.DGpgUsageHistory
import com.mahdiwafy.keyvault.common.usecase.AddGpgUsageHistory

class AddGpgUsageHistoryImpl(
    private val gpgUsageHistoryRepository: GpgUsageHistoryRepository,
) : AddGpgUsageHistory {
    override fun invoke(request: AddGpgUsageHistoryRequest) = kotlin.run {
        val model = DGpgUsageHistory(
            cipherId = request.cipherId,
            sessionId = request.sessionId,
            caller = request.caller,
            request = request.request,
            response = request.response,
            fingerprint = request.fingerprint,
            keygrip = request.keygrip,
            instant = request.instant,
            eventId = request.eventId,
        )
        gpgUsageHistoryRepository.put(model)
    }
}
