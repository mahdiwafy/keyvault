package com.mahdiwafy.keyvault.android.downloader.journal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.model.DGpgUsageHistory
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.util.sqldelight.flatMapQueryToList
import com.mahdiwafy.keyvault.common.util.sqldelight.flatMapQueryToOne
import com.mahdiwafy.keyvault.data.GpgUsageHistory
import com.mahdiwafy.keyvault.data.GpgUsageHistoryQueries
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

class GpgUsageHistoryRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val dispatcher: CoroutineDispatcher,
) : GpgUsageHistoryRepository {
    companion object {
        private const val TAG = "GpgUsageHistoryRepository"
    }

    override fun get(): Flow<List<DGpgUsageHistory>> = getRecent()

    override fun getRecent(
        limit: Long,
    ): Flow<List<DGpgUsageHistory>> =
        daoEffect { dao ->
            dao.getRecent(limit = limit)
        }
            .flatMapQueryToList(dispatcher)
            .map { entities ->
                entities.map(GpgUsageHistory::toDomain)
            }

    override fun getByCipherId(
        cipherId: String,
        limit: Long,
    ): Flow<List<DGpgUsageHistory>> =
        daoEffect { dao ->
            dao.getByCipherId(
                cipherId = cipherId,
                limit = limit,
            )
        }
            .flatMapQueryToList(dispatcher)
            .map { entities ->
                entities.map(GpgUsageHistory::toDomain)
            }

    override fun getCount(): Flow<Long> =
        daoEffect { dao ->
            dao.getCount()
        }
            .flatMapQueryToOne(dispatcher)

    override fun put(model: DGpgUsageHistory): IO<Unit> =
        databaseManager.mutate(TAG) { db ->
            db.gpgUsageHistoryQueries.insert(
                cipherId = model.cipherId,
                sessionId = model.sessionId,
                caller = model.caller,
                request = model.request,
                response = model.response,
                fingerprint = model.fingerprint,
                keygrip = model.keygrip,
                createdAt = model.instant,
                eventId = model.eventId,
            )
            Unit
        }

    override fun removeAll(): IO<Unit> =
        databaseManager.mutate(TAG) { db ->
            db.gpgUsageHistoryQueries.deleteAll()
            Unit
        }

    override fun removeOlderThan(
        cutoff: Instant,
    ): IO<Unit> =
        databaseManager.mutate(TAG) { db ->
            db.gpgUsageHistoryQueries.deleteOlderThan(cutoff = cutoff)
            Unit
        }

    private inline fun <T> daoEffect(
        crossinline block: suspend (GpgUsageHistoryQueries) -> T,
    ): IO<T> = databaseManager
        .get()
        .effectMap(dispatcher) { db ->
            block(db.gpgUsageHistoryQueries)
        }
}

private fun GpgUsageHistory.toDomain(): DGpgUsageHistory = DGpgUsageHistory(
    id = id.toString(),
    cipherId = cipherId,
    sessionId = sessionId,
    caller = caller,
    request = request,
    response = response,
    fingerprint = fingerprint,
    keygrip = keygrip,
    instant = createdAt,
    eventId = eventId,
)
