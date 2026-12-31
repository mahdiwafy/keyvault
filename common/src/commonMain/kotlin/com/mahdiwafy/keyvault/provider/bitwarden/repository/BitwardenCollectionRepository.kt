package com.mahdiwafy.keyvault.provider.bitwarden.repository

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCollection
import kotlinx.coroutines.flow.Flow

interface BitwardenCollectionRepository : BaseRepository<BitwardenCollection> {
    /** The collections, each with the revision of its row: 0 for the other account types. */
    fun getWithRevisions(): Flow<List<Pair<BitwardenCollection, Long>>>
}
