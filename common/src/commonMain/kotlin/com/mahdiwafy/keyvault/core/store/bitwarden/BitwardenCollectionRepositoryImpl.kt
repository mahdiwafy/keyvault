package com.mahdiwafy.keyvault.core.store.bitwarden

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenCollectionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class BitwardenCollectionRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : BitwardenCollectionRepository {
    override fun get(): Flow<List<BitwardenCollection>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.collectionQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map {
                    it.map { it.data_ }
                }
        }

    override fun getWithRevisions(): Flow<List<Pair<BitwardenCollection, Long>>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.collectionQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map { rows ->
                    rows.map { it.data_ to it.revision }
                }
        }

    override fun put(model: BitwardenCollection): IO<Unit> = databaseManager
        .get()
        .map {
            TODO()
        }
}
