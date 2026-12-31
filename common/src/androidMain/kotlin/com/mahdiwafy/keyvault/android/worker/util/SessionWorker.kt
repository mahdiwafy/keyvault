package com.mahdiwafy.keyvault.android.worker.util

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.di.KeyVaultKoinOwner
import com.mahdiwafy.keyvault.di.keyvaultKoin
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

abstract class SessionWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params), KeyVaultKoinOwner {
    companion object {
        private const val SESSION_TIMEOUT_MS = 1000L
    }

    final override val koin get() = applicationContext.keyvaultKoin()

    private val getVaultSession: GetVaultSession by lazy { koin.get() }

    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun doWork(): Result = getVaultSession()
        .distinctUntilChanged()
        .flatMapLatest { session ->
            when (session) {
                is MasterSession.Key -> flow<Result> {
                    val result = doWork(session)
                    emit(result)
                }

                is MasterSession.Empty -> flow<Result> {
                    delay(SESSION_TIMEOUT_MS)
                    val result = Result.failure()
                    emit(result)
                }
            }
        }
        .first()

    abstract suspend fun doWork(session: MasterSession.Key): Result
}
