package com.mahdiwafy.keyvault.android.downloader.journal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DBarcodeUsageHistory
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BaseRepository
import kotlinx.coroutines.flow.Flow

interface BarcodeUsageHistoryRepository : BaseRepository<DBarcodeUsageHistory> {
    fun getById(
        id: String,
    ): Flow<DBarcodeUsageHistory?>

    fun getRecent(
        limit: Long = 100L,
    ): Flow<List<DBarcodeUsageHistory>>

    fun removeAll(): IO<Unit>
}
