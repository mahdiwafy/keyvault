package com.mahdiwafy.keyvault.common.service.vault

import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

/**
 * @author Wafy
 */
interface SessionMetadataReadRepository {
    fun getLastPasswordUseTimestamp(): Flow<Instant?>
}
