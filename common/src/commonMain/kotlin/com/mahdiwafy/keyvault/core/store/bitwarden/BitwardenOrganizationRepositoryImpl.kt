package com.mahdiwafy.keyvault.core.store.bitwarden

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenOrganizationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class BitwardenOrganizationRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : BitwardenOrganizationRepository {
    override fun get(): Flow<List<BitwardenOrganization>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.organizationQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map {
                    it.map { it.data_ }
                }
        }

    override fun getByAccountId(id: AccountId): IO<List<BitwardenOrganization>> = databaseManager
        .get()
        .effectMap(dispatcher) { db ->
            val list = db.organizationQueries
                .getByAccountId(accountId = id.id)
                .executeAsList()
            list.map { it.data_ }
        }

    override fun put(model: BitwardenOrganization): IO<Unit> = databaseManager
        .get()
        .map {
            TODO()
        }
}
