package com.mahdiwafy.keyvault.common.service.vault

import com.mahdiwafy.keyvault.common.model.PersistedSession
import kotlinx.coroutines.flow.Flow

/**
 * @author Wafy
 */
interface KeyReadRepository {
    /**
     * Returns a flow of master key.
     */
    fun get(): Flow<PersistedSession?>
}
