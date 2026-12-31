package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.MarkAllWatchtowerAlertAsRead
import kotlin.time.Clock

/**
 * @author Wafy
 */
class MarkAllWatchtowerAlertAsReadImpl(
    private val databaseManager: VaultDatabaseManager,
) : MarkAllWatchtowerAlertAsRead {
    override fun invoke(
    ): IO<Unit> = databaseManager.mutate("MarkAllWatchtowerAlertAsRead") { db ->
        db.transaction {
            db.watchtowerThreatQueries.markAllAsRead()
            db.watchtowerThreatOwnReadQueries.importRead(
                groupId = P2pGroupId.APP_LINK_ID,
                now = Clock.System.now().toEpochMilliseconds(),
            )
        }
    }
}
