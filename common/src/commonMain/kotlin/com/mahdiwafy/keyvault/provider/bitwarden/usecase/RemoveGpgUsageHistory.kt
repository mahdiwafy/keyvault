package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.android.downloader.journal.GpgUsageHistoryRepository
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.usecase.RemoveGpgUsageHistory

class RemoveGpgUsageHistoryImpl(
    private val gpgUsageHistoryRepository: GpgUsageHistoryRepository,
) : RemoveGpgUsageHistory {
    override fun invoke(): IO<Unit> = gpgUsageHistoryRepository.removeAll()
}
