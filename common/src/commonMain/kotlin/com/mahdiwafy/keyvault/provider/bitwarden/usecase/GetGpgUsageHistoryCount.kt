package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.GpgUsageHistoryRepository
import com.mahdiwafy.keyvault.common.usecase.GetGpgUsageHistoryCount
import kotlinx.coroutines.flow.Flow

class GetGpgUsageHistoryCountImpl(
    private val gpgUsageHistoryRepository: GpgUsageHistoryRepository,
) : GetGpgUsageHistoryCount {
    override fun invoke(): Flow<Long> = gpgUsageHistoryRepository.getCount()
}
