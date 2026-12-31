package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.create.EditSource
import com.mahdiwafy.keyvault.common.model.create.SendVersion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 */
interface GetSends : () -> Flow<List<DSend>> {
    /** Read-only sources cannot authorize a versioned update. */
    fun observeForEdit(accountId: String, id: String): Flow<EditSource<DSend, SendVersion>?> = flowOf(null)
}
