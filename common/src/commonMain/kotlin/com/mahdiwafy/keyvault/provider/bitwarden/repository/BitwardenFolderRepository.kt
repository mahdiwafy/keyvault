package com.mahdiwafy.keyvault.provider.bitwarden.repository

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolder
import kotlinx.coroutines.flow.Flow

interface BitwardenFolderRepository : BaseRepository<BitwardenFolder> {
    /** The folders, each with the revision of its row: 0 for the other account types. */
    fun getWithRevisions(): Flow<List<Pair<BitwardenFolder, Long>>>
}
