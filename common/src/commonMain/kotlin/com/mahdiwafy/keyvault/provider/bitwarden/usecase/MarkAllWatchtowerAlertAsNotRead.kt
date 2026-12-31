package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.MarkAllWatchtowerAlertAsNotRead

/**
 * @author Wafy
 */
class MarkAllWatchtowerAlertAsNotReadImpl(
    private val databaseManager: VaultDatabaseManager,
) : MarkAllWatchtowerAlertAsNotRead {
    override fun invoke(
    ): IO<Unit> = databaseManager.mutate("MarkAllWatchtowerAlertAsNotRead") { db ->
        db.watchtowerThreatQueries
            .markAllAsNotRead()
    }
}
