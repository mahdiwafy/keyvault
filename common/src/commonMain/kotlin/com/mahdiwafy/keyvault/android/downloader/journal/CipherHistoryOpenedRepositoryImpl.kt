package com.mahdiwafy.keyvault.android.downloader.journal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.model.DCipherOpenedHistory
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.util.sqldelight.flatMapQueryToList
import com.mahdiwafy.keyvault.common.util.sqldelight.flatMapQueryToOne
import com.mahdiwafy.keyvault.data.CipherUsageHistoryQueries
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CipherHistoryOpenedRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : CipherHistoryOpenedRepository {
    override fun getCount(): Flow<Long> =
        daoEffect { dao ->
            dao.getCount()
        }
            .flatMapQueryToOne(dispatcher)

    override fun get(): Flow<List<DCipherOpenedHistory>> = getRecent()

    override fun getRecent(): Flow<List<DCipherOpenedHistory>> =
        daoEffect { dao ->
            dao.getDistinctRecent(100)
        }
            .flatMapQueryToList(dispatcher)
            .map { entities ->
                entities
                    .mapNotNull { entity ->
                        val instant = entity.createdAt
                        // should never happen
                            ?: return@mapNotNull null
                        DCipherOpenedHistory(
                            cipherId = entity.cipherId,
                            instant = instant,
                        )
                    }
            }

    override fun getPopular(): Flow<List<DCipherOpenedHistory>> =
        daoEffect { dao ->
            dao.getDistinctPopular(100)
        }
            .flatMapQueryToList(dispatcher)
            .map { entities ->
                entities
                    .map { entity ->
                        DCipherOpenedHistory(
                            cipherId = entity.cipherId,
                            instant = entity.createdAt,
                        )
                    }
            }

    override fun getCredentialLastUsed(
        cipherId: String,
        credentialId: String,
    ): Flow<Instant?> =
        daoEffect { dao ->
            dao.getUsedPasskeyById(
                cipherId = cipherId,
                credentialId = credentialId,
                limit = 1L,
            )
        }
            .flatMapQueryToList(dispatcher)
            .map { entities ->
                val entity = entities.firstOrNull()
                entity?.createdAt
            }

    override fun getLastUsed(
        cipherIds: Collection<String>,
        types: Collection<Long>,
    ): Flow<Map<String, Instant>> =
        daoEffect { dao ->
            dao.getLastUsedByCipherIds(
                cipherIds = cipherIds,
                types = types,
            )
        }
            .flatMapQueryToList(dispatcher)
            .map { entities ->
                entities.associate { entity ->
                    entity.cipherId to entity.createdAt
                }
            }

    override fun put(model: DCipherOpenedHistory): IO<Unit> =
        daoEffect { dao ->
            TODO()
        }

    override fun removeAll(): IO<Unit> =
        daoEffect { dao ->
            dao.deleteAll()
        }

    override fun removeOlderThan(cutoff: Instant): IO<Unit> =
        databaseManager.mutate("CipherHistoryOpenedRepository.removeOlderThan") { db ->
            db.cipherUsageHistoryQueries.deleteOlderThan(cutoff)
        }

    private inline fun <T> daoEffect(
        crossinline block: suspend (CipherUsageHistoryQueries) -> T,
    ): IO<T> = databaseManager
        .get()
        .effectMap(dispatcher) { db ->
            val dao = db.cipherUsageHistoryQueries
            block(dao)
        }
}
