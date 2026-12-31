package com.mahdiwafy.keyvault.common.service.vault

import com.mahdiwafy.keyvault.common.io.IO
import kotlin.time.Instant

/**
 * @author Wafy
 */
interface SessionMetadataReadWriteRepository : SessionMetadataReadRepository {
    fun setLastPasswordUseTimestamp(
        instant: Instant?,
    ): IO<Unit>
}
