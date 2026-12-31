package com.mahdiwafy.keyvault.core.store.bitwarden

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenFolderRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class BitwardenFolderRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : BitwardenFolderRepository {
    override fun get(): Flow<List<BitwardenFolder>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.folderQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map {
                    it.map { it.data_ }
                }
        }

    override fun getWithRevisions(): Flow<List<Pair<BitwardenFolder, Long>>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.folderQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map { rows ->
                    rows.map { it.data_ to it.revision }
                }
        }

    override fun put(model: BitwardenFolder): IO<Unit> = databaseManager
        .get()
        .map {
            TODO()
        }
}
