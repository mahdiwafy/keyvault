package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.android.downloader.journal.BarcodeUsageHistoryRepository
import com.mahdiwafy.keyvault.common.usecase.GetBarcodeUsageHistory

class GetBarcodeUsageHistoryImpl(
    private val barcodeUsageHistoryRepository: BarcodeUsageHistoryRepository,
) : GetBarcodeUsageHistory {
    override fun invoke(id: String) = barcodeUsageHistoryRepository.getById(id)
}
