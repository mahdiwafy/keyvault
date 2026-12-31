package com.mahdiwafy.keyvault.common.service.vault

import com.mahdiwafy.keyvault.common.model.MasterSession
import kotlinx.coroutines.flow.Flow

/**
 * @author Wafy
 */
interface SessionReadRepository {
    fun get(): Flow<MasterSession?>
}
