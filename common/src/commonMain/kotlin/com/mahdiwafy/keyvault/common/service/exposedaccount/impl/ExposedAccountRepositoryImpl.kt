package com.mahdiwafy.keyvault.common.service.exposedaccount.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.exposed.ExposedDatabaseManager
import com.mahdiwafy.keyvault.common.service.exposedaccount.ExposedAccount
import com.mahdiwafy.keyvault.common.service.exposedaccount.ExposedAccountEntry
import com.mahdiwafy.keyvault.common.service.exposedaccount.ExposedAccountRegistration
import com.mahdiwafy.keyvault.common.service.exposedaccount.ExposedAccountRepository
import com.mahdiwafy.keyvault.common.util.sqldelight.flatMapQueryToList
import com.mahdiwafy.keyvault.dataexposed.Account as ExposedAccountEntity
import com.mahdiwafy.keyvault.dataexposed.DatabaseExposed
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ExposedAccountRepositoryImpl(
    private val exposedDatabaseManager: ExposedDatabaseManager,
    private val cryptoGenerator: CryptoGenerator,
    private val dispatcher: CoroutineDispatcher,
) : ExposedAccountRepository {
    /**
     * Serialises the read-modify-write of the entry table.
     *
     * Minting is not idempotent, so two concurrent writers could otherwise both
     * generate an id for the same new account and register the loser's — leaving
     * the platform holding an id that is not the persisted one.
     */
    private val mutex = Mutex()

    override fun get(): Flow<List<ExposedAccount>> = daoEffect { db ->
        db.accountQueries.get()
    }
        .flatMapQueryToList(dispatcher)
        .map { entities -> entities.map(::parseEntity) }

    override fun getRegistrations(): Flow<List<ExposedAccountRegistration>> = daoEffect { db ->
        val queries = db.credentialExchangeExportEntryQueries
        queries.getRegistrations { accountId, name, entryId ->
            ExposedAccountRegistration(
                accountId = accountId,
                entryId = entryId,
                label = name,
            )
        }
    }.flatMapQueryToList(dispatcher)

    override fun resolveEntry(
        entryId: String,
    ): IO<ExposedAccountEntry?> = daoEffect { db ->
        val entry = db.credentialExchangeExportEntryQueries
            .getByEntryId(entryId)
            .executeAsOneOrNull()
            ?: return@daoEffect null
        val account = db.accountQueries
            .getByAccountId(entry.accountId)
            .executeAsOneOrNull()
            ?.let(::parseEntity)
        ExposedAccountEntry(
            accountId = entry.accountId,
            account = account,
        )
    }

    override fun replaceAll(
        accounts: List<ExposedAccount>,
        allAccountIds: Set<String>,
    ): IO<Unit> = daoEffect { db ->
        mutex.withLock {
            db.transaction {
                // The account rows are a pure projection of the profiles, so
                // rewriting them wholesale is safe and matches the SSH/GPG mirrors.
                // The entry table is emphatically NOT rewritten — see
                // `mintMissingEntries`.
                db.accountQueries.deleteAll()
                accounts.forEach { account ->
                    db.accountQueries.insert(
                        accountId = account.accountId,
                        name = account.name,
                    )
                }
                mintMissingEntries(db, allAccountIds)
            }
        }
    }

    /**
     * Gives every id in [accountIds] an entry id if it has none.
     *
     * `INSERT OR IGNORE` is what preserves an existing id: rotating one silently
     * invalidates the registration the platform is holding, which surfaces only as
     * the account's picker row no longer working.
     */
    private fun mintMissingEntries(
        db: DatabaseExposed,
        accountIds: Set<String>,
    ) {
        accountIds.forEach { accountId ->
            db.credentialExchangeExportEntryQueries.insert(
                accountId = accountId,
                entryId = cryptoGenerator.uuid(),
            )
        }
    }

    private fun parseEntity(
        entity: ExposedAccountEntity,
    ): ExposedAccount = ExposedAccount(
        accountId = entity.accountId,
        name = entity.name,
    )

    private inline fun <T> daoEffect(
        crossinline block: suspend (DatabaseExposed) -> T,
    ): IO<T> = ioEffect(dispatcher) {
        val db = exposedDatabaseManager
            .get().bind()
        block(db)
    }
}
