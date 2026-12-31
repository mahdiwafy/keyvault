package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.common.usecase.SyncById
import kotlinx.coroutines.GlobalScope

/**
 * @author Wafy
 */
class QueueSyncByIdImpl(
    private val syncById: SyncById,
) : QueueSyncById {
    companion object {
        private const val TAG = "QueueSyncById.bitwarden"
    }

    override fun invoke(accountId: AccountId): IO<Unit> = ioEffect {
        syncById(accountId)
            .attempt()
            .launchIn(GlobalScope)
    }
}
