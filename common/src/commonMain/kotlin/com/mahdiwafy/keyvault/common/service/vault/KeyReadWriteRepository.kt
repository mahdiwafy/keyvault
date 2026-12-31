package com.mahdiwafy.keyvault.common.service.vault

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.PersistedSession

/**
 * @author Wafy
 */
interface KeyReadWriteRepository : KeyReadRepository {
    fun put(session: PersistedSession?): IO<Unit>
}
