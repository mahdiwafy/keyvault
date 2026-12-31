package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.android.downloader.journal.BarcodeUsageHistoryRepository
import com.mahdiwafy.keyvault.common.model.DBarcodeUsageHistory
import com.mahdiwafy.keyvault.common.usecase.PutBarcodeUsageHistory
import kotlin.time.Clock

class PutBarcodeUsageHistoryImpl(
    private val barcodeUsageHistoryRepository: BarcodeUsageHistoryRepository,
) : PutBarcodeUsageHistory {
    override fun invoke(
        id: String,
        type: String,
    ) = barcodeUsageHistoryRepository.put(
        DBarcodeUsageHistory(
            id = id,
            type = type,
            createdAt = Clock.System.now(),
        ),
    )
}
