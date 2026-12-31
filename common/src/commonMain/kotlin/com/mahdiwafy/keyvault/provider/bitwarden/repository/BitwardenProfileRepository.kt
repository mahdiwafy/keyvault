package com.mahdiwafy.keyvault.provider.bitwarden.repository

import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfile
import kotlinx.coroutines.flow.Flow

interface BitwardenProfileRepository : BaseRepository<BitwardenProfile> {
    fun getById(id: AccountId): Flow<BitwardenProfile?>
}
