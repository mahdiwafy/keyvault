package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.CipherId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.watchtower.recordWatchtowerReads
import com.mahdiwafy.keyvault.common.usecase.MarkWatchtowerAlertAsRead
import kotlin.time.Clock

/**
 * @author Wafy
 */
class MarkWatchtowerAlertAsReadImpl(
    private val databaseManager: VaultDatabaseManager,
) : MarkWatchtowerAlertAsRead {
    override fun invoke(
        cipherId: CipherId,
    ): IO<Unit> = databaseManager.mutate("MarkWatchtowerAlertAsRead") { db ->
        db.transaction {
            db.watchtowerThreatQueries.markAsRead(cipherId = cipherId.id)
            db.recordWatchtowerReads(listOf(cipherId.id), Clock.System.now().toEpochMilliseconds())
        }
    }
}
