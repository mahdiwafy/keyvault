package com.mahdiwafy.keyvault.core.store.bitwarden

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenProfileRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class BitwardenProfileRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : BitwardenProfileRepository {
    override fun get(): Flow<List<BitwardenProfile>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.profileQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map {
                    it.map { it.data_ }
                }
        }

    override fun getById(id: AccountId): Flow<BitwardenProfile?> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.profileQueries
                .getByAccountId(accountId = id.id)
                .asFlow()
                .mapToOneOrNull(dispatcher)
                .map {
                    it?.data_
                }
        }

    override fun put(model: BitwardenProfile): IO<Unit> = databaseManager
        .get()
        .effectMap(dispatcher) { db ->
            db.profileQueries.insert(
                model,
                accountId = model.accountId,
                profileId = model.profileId,
            )
        }
}
