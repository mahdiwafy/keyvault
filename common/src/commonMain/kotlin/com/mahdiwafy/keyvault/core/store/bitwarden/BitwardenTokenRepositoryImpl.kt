package com.mahdiwafy.keyvault.core.store.bitwarden

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

class BitwardenTokenRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : BitwardenTokenRepository {
    override fun get(): Flow<List<BitwardenToken>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.accountQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map {
                    it.mapNotNull { it.data_ as? BitwardenToken }
                }
        }

    override fun getById(id: AccountId): IO<BitwardenToken?> = databaseManager
        .get()
        .effectMap(dispatcher) { db ->
            val infoEntity = db.accountQueries
                .getByAccountId(accountId = id.id)
                .executeAsOneOrNull()
            infoEntity?.data_ as? BitwardenToken?
        }

    override fun put(model: BitwardenToken): IO<Unit> = databaseManager
        .get()
        .effectMap(dispatcher) {
            it.accountQueries.insert(
                accountId = model.id,
                data = model,
            )
        }
}

class ServiceTokenRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : ServiceTokenRepository {
    override fun get(): Flow<List<ServiceToken>> = databaseManager
        .get()
        .asFlow()
        .flatMapLatest { db ->
            db.accountQueries
                .get()
                .asFlow()
                .mapToList(dispatcher)
                .map {
                    it.map { it.data_ }
                }
        }
        .shareIn(GlobalScope, SharingStarted.WhileSubscribed(1000L), replay = 1)

    override fun getById(id: AccountId): IO<ServiceToken?> = databaseManager
        .get()
        .effectMap(dispatcher) { db ->
            val infoEntity = db.accountQueries
                .getByAccountId(accountId = id.id)
                .executeAsOneOrNull()
            infoEntity?.data_
        }

    override fun put(model: ServiceToken): IO<Unit> = databaseManager
        .get()
        .effectMap(dispatcher) {
            it.accountQueries.insert(
                accountId = model.id,
                data = model,
            )
        }
}
