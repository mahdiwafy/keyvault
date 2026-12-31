package com.mahdiwafy.keyvault.android.downloader.journal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DSshUsageHistory
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BaseRepository
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface SshUsageHistoryRepository : BaseRepository<DSshUsageHistory> {
    fun getRecent(
        limit: Long = 100L,
    ): Flow<List<DSshUsageHistory>>

    fun getByCipherId(
        cipherId: String,
        limit: Long = 100L,
    ): Flow<List<DSshUsageHistory>>

    fun getCount(): Flow<Long>

    fun removeAll(): IO<Unit>

    /** Removes the entries created before the [cutoff]. */
    fun removeOlderThan(
        cutoff: Instant,
    ): IO<Unit>
}
