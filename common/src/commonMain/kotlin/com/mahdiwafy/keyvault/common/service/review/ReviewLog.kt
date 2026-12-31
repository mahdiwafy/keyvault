package com.mahdiwafy.keyvault.common.service.review

import com.mahdiwafy.keyvault.common.io.IO
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface ReviewLog {
    fun setLastRequestedAt(
        requestedAt: Instant,
    ): IO<Unit>

    fun getLastRequestedAt(): Flow<Instant?>
}
