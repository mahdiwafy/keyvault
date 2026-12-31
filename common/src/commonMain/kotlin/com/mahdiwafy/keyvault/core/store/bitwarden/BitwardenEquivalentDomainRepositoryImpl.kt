package com.mahdiwafy.keyvault.core.store.bitwarden

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenDomainRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class BitwardenEquivalentDomainRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : BitwardenDomainRepository {
    override fun get(): Flow<List<BitwardenEquivalentDomain>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.equivalentDomainsQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map {
                    it.map { it.data_ }
                }
        }

    override fun put(model: BitwardenEquivalentDomain): IO<Unit> = databaseManager
        .get()
        .map {
            TODO()
        }
}
