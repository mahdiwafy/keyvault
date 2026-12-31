package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import kotlin.time.Instant

fun interface RemoveCipherUsageHistoryOlderThan {
    operator fun invoke(cutoff: Instant): IO<Unit>
}
