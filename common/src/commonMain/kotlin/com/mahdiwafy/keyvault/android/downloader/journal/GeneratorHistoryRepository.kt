package com.mahdiwafy.keyvault.android.downloader.journal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGeneratorHistory
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BaseRepository
import kotlin.time.Instant

interface GeneratorHistoryRepository : BaseRepository<DGeneratorHistory> {
    fun removeOlderThan(cutoff: Instant): IO<Unit>

    fun removeAll(): IO<Unit>

    fun removeByIds(
        ids: Set<String>,
    ): IO<Unit>
}
