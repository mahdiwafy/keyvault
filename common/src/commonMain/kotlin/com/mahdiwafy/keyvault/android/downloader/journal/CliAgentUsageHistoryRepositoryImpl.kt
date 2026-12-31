package com.mahdiwafy.keyvault.android.downloader.journal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.model.CliAgentUsageDetails
import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryClient
import com.mahdiwafy.keyvault.common.model.DCliAgentUsageHistory
import com.mahdiwafy.keyvault.common.model.decodeCliAgentUsageDetailsOrNull
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.util.sqldelight.flatMapQueryToList
import com.mahdiwafy.keyvault.common.util.sqldelight.flatMapQueryToOne
import com.mahdiwafy.keyvault.data.CliAgentUsageHistory
import com.mahdiwafy.keyvault.data.CliAgentUsageHistoryQueries
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlin.time.Instant

// Every client shares one table, so a write re-runs the queries of
// the other clients too; their unchanged results are not emitted.
class CliAgentUsageHistoryRepositoryImpl(
    private val databaseManager: VaultDatabaseManager,
    private val json: Json,
    private val dispatcher: CoroutineDispatcher,
) : CliAgentUsageHistoryRepository {
    companion object {
        private const val TAG = "CliAgentUsageHistoryRepository"
    }

    override fun getRecent(
        client: CliAgentUsageHistoryClient,
        limit: Long,
    ): Flow<List<DCliAgentUsageHistory>> =
        daoEffect { dao ->
            dao.getRecentByClient(
                client = client,
                limit = limit,
            )
        }
            .flatMapQueryToList(dispatcher)
            .map { entities ->
                entities.map { it.toDomain(json) }
            }
            .distinctUntilChanged()

    override fun getByCipherId(
        cipherId: String,
        limit: Long,
    ): Flow<List<DCliAgentUsageHistory>> =
        daoEffect { dao ->
            dao.getByCipherId(
                cipherId = cipherId,
                limit = limit,
            )
        }
            .flatMapQueryToList(dispatcher)
            .map { entities ->
                entities.map { it.toDomain(json) }
            }
            .distinctUntilChanged()

    override fun getCount(
        client: CliAgentUsageHistoryClient,
    ): Flow<Long> =
        daoEffect { dao ->
            dao.getCountByClient(client = client)
        }
            .flatMapQueryToOne(dispatcher)
            .distinctUntilChanged()

    override fun put(model: DCliAgentUsageHistory): IO<Unit> =
        databaseManager.mutate(TAG) { db ->
            db.cliAgentUsageHistoryQueries.insert(
                cipherId = model.cipherId,
                sessionId = model.sessionId,
                client = model.client,
                caller = model.caller,
                clientName = model.clientName,
                request = model.request,
                response = model.response,
                errorCode = model.errorCode,
                command = model.command,
                path = model.path,
                createdAt = model.instant,
                eventId = model.eventId,
                clientId = model.clientId,
                details = model.details
                    ?.let { json.encodeToString(CliAgentUsageDetails.serializer(), it) },
            )
        }

    override fun removeByClient(
        client: CliAgentUsageHistoryClient,
    ): IO<Unit> =
        databaseManager.mutate(TAG) { db ->
            db.cliAgentUsageHistoryQueries.deleteByClient(client = client)
        }

    override fun removeOlderThan(
        cutoff: Instant,
    ): IO<Unit> =
        databaseManager.mutate(TAG) { db ->
            db.cliAgentUsageHistoryQueries.deleteOlderThan(cutoff = cutoff)
            Unit
        }

    private inline fun <T> daoEffect(
        crossinline block: suspend (CliAgentUsageHistoryQueries) -> T,
    ): IO<T> = databaseManager
        .get()
        .effectMap(dispatcher) { db ->
            block(db.cliAgentUsageHistoryQueries)
        }
}

private fun CliAgentUsageHistory.toDomain(json: Json): DCliAgentUsageHistory = DCliAgentUsageHistory(
    id = id.toString(),
    cipherId = cipherId,
    sessionId = sessionId,
    client = client,
    caller = caller,
    clientName = clientName,
    request = request,
    response = response,
    errorCode = errorCode,
    command = command,
    path = path,
    clientId = clientId,
    details = details?.let(json::decodeCliAgentUsageDetailsOrNull),
    instant = createdAt,
    eventId = eventId,
)
