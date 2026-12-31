package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.GpgUsageHistoryRepository
import com.mahdiwafy.keyvault.common.model.DGpgUsageHistory
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryMode
import com.mahdiwafy.keyvault.common.usecase.GetGpgUsageHistory
import kotlinx.coroutines.flow.Flow

class GetGpgUsageHistoryImpl(
    private val gpgUsageHistoryRepository: GpgUsageHistoryRepository,
) : GetGpgUsageHistory {
    override fun invoke(
        mode: GpgUsageHistoryMode,
    ): Flow<List<DGpgUsageHistory>> = when (mode) {
        is GpgUsageHistoryMode.Recent -> gpgUsageHistoryRepository.getRecent()
        is GpgUsageHistoryMode.Cipher -> gpgUsageHistoryRepository.getByCipherId(mode.cipherId)
    }
}
