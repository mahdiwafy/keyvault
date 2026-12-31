package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.ResetAllWatchtowerAlert
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerResetState

/**
 * @author Wafy
 */
internal class ResetAllWatchtowerAlertImpl(
    private val databaseManager: VaultDatabaseManager,
    private val resetState: WatchtowerResetState,
) : ResetAllWatchtowerAlert {
    override fun invoke(
    ): IO<Unit> = databaseManager.mutate("ResetAllWatchtowerAlert") { db ->
        db.watchtowerThreatQueries.deleteAll()
        resetState.invalidate()
    }
}
