package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.common.service.staging.SpoolLimits
import com.mahdiwafy.keyvault.common.service.staging.StagingPurpose
import com.mahdiwafy.keyvault.common.service.staging.StagingSpoolFactory
import com.mahdiwafy.keyvault.util.io.spool.AdaptiveSpool
import com.mahdiwafy.keyvault.util.io.spool.ByteStoreWriter

/** Stages everything in memory up to the maximum and records each purpose; spilling fails. */
internal class MemoryStagingSpoolFactory : StagingSpoolFactory {
    val purposes = mutableListOf<StagingPurpose>()

    override fun create(
        purpose: StagingPurpose,
        limits: SpoolLimits,
        checkCancellation: () -> Unit,
        limitExceeded: (maximumBytes: Long) -> Throwable,
    ): ByteStoreWriter {
        purposes += purpose
        return AdaptiveSpool(
            memoryLimitBytes = limits.maximumBytes,
            maximumBytes = limits.maximumBytes,
            spillFactory = { error("Tests never spill.") },
            limitExceeded = limitExceeded,
        )
    }
}
