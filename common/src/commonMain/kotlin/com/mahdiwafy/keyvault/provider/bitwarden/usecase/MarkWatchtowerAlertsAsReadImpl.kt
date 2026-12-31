package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.CipherId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.watchtower.recordWatchtowerReads
import com.mahdiwafy.keyvault.common.usecase.MarkWatchtowerAlertsAsRead
import kotlin.time.Clock

/**
 * @author Wafy
 */
class MarkWatchtowerAlertsAsReadImpl(
    private val databaseManager: VaultDatabaseManager,
) : MarkWatchtowerAlertsAsRead {
    private companion object {
        // Stay below SQLite's traditional 999 bind-parameter limit.
        const val CIPHER_IDS_BATCH_SIZE = 900
    }

    override fun invoke(
        cipherIds: Set<CipherId>,
    ): IO<Unit> = databaseManager.mutate("MarkWatchtowerAlertsAsRead") { db ->
        if (cipherIds.isEmpty()) return@mutate

        val queries = db.watchtowerThreatQueries
        queries.transaction {
            cipherIds.chunked(CIPHER_IDS_BATCH_SIZE).forEach { batch ->
                val ids = batch.map { it.id }
                queries.markAsReadByCipherIds(cipherIds = ids)
                db.recordWatchtowerReads(ids, Clock.System.now().toEpochMilliseconds())
            }
        }
    }
}
