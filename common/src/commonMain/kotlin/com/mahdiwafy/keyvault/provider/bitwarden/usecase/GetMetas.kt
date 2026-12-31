package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DMeta
import com.mahdiwafy.keyvault.common.usecase.GetMetas
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenMeta
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenMetaRepository
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.shareIn

/**
 * @author Wafy
 */
class GetMetasImpl(
    private val metaRepository: BitwardenMetaRepository,
    private val windowCoroutineScope: WindowCoroutineScope,
    driveAvailable: Boolean,
    /** Why accounts fail to sync beyond what their rows say, by the local id of the account. */
    failures: Flow<Map<String, BitwardenMeta.LastSyncResult.Failure>> = flowOf(emptyMap()),
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetMetas {
    companion object {
        private const val TAG = "GetMetas.bitwarden"
    }

    private val sharedFlow = combine(metaRepository.get(), failures) { list, failuresByAccount ->
        list.map { meta ->
            val failure = failuresByAccount[meta.accountId]
                ?.takeUnless { meta.lastSyncResult is BitwardenMeta.LastSyncResult.Failure }
            val current = if (failure != null) meta.copy(lastSyncResult = failure) else meta
            current.toDomain(driveAvailable)
        }
    }
        .flowOn(dispatcher)
        .shareIn(windowCoroutineScope, SharingStarted.WhileSubscribed(5000L), replay = 1)

    override fun invoke(): Flow<List<DMeta>> = sharedFlow
}
