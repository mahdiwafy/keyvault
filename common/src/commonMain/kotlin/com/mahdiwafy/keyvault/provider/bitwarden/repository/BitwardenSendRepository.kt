package com.mahdiwafy.keyvault.provider.bitwarden.repository

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenSend
import kotlinx.coroutines.flow.Flow

interface BitwardenSendRepository : BaseRepository<BitwardenSend> {
    /** Read the Send and its local revision from the same row. */
    fun observeForEdit(id: String): Flow<Pair<BitwardenSend, Long>?>
}
