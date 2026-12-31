package com.mahdiwafy.keyvault.copy

import android.app.Application
import android.content.Context
import com.mahdiwafy.keyvault.android.worker.SyncWorker
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.usecase.QueueSyncAll
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository

/**
 * @author Wafy
 */
class QueueSyncAllAndroid(
    private val context: Context,
    private val tokenRepository: ServiceTokenRepository,
) : QueueSyncAll {

    override fun invoke(): IO<Unit> = ioEffect {
        val accounts = tokenRepository.getSnapshot().bind()
        SyncWorker.enqueueOnce(
            context = context,
            accounts = accounts,
        )
    }
}
