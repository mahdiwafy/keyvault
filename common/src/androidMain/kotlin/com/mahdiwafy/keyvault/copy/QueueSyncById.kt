package com.mahdiwafy.keyvault.copy

import android.content.Context
import com.mahdiwafy.keyvault.android.worker.SyncWorker
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository

/**
 * @author Wafy
 */
class QueueSyncByIdAndroid(
    private val context: Context,
    private val tokenRepository: ServiceTokenRepository,
) : QueueSyncById {

    override fun invoke(
        accountId: AccountId,
    ): IO<Unit> = ioEffect {
        val account = tokenRepository.getById(accountId).bind()
            ?: return@ioEffect
        SyncWorker.enqueueOnce(
            context = context,
            accounts = listOf(account),
        )
    }
}
