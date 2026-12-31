package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.QueueSyncAll
import com.mahdiwafy.keyvault.common.usecase.SyncAll
import kotlinx.coroutines.GlobalScope

/**
 * @author Wafy
 */
class QueueSyncAllImpl(
    private val syncAll: SyncAll,
) : QueueSyncAll {
    companion object {
        private const val TAG = "QueueSyncById.bitwarden"
    }

    override fun invoke(): IO<Unit> = ioEffect {
        syncAll()
            .attempt()
            .launchIn(GlobalScope)
    }
}
