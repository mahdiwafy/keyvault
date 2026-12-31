package com.mahdiwafy.keyvault.common.service.vault

import com.mahdiwafy.keyvault.common.model.MasterSession

/**
 * @author Wafy
 */
interface SessionReadWriteRepository : SessionReadRepository {
    fun put(key: MasterSession)
}
