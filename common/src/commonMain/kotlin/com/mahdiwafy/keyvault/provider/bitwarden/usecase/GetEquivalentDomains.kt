package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DEquivalentDomains
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.usecase.GetEquivalentDomains
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.util.withLogTimeOfFirstEvent
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenEquivalentDomain
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.toDomain
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenDomainRepository
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

/**
 * @author Wafy
 */
class GetEquivalentDomainsImpl(
    private val logRepository: LogRepository,
    private val domainRepository: BitwardenDomainRepository,
    private val windowCoroutineScope: WindowCoroutineScope,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetEquivalentDomains {
    companion object {
        private const val TAG = "GetEquivalentDomains.bitwarden"
    }

    private val sharedFlow = domainRepository
        .get()
        .map { list ->
            list
                .distinctBy { it.entryId to it.accountId }
                .map(BitwardenEquivalentDomain::toDomain)
        }
        .withLogTimeOfFirstEvent(logRepository, TAG)
        .flowOn(dispatcher)
        .shareIn(windowCoroutineScope, SharingStarted.WhileSubscribed(5000L, replayExpirationMillis = 0), replay = 1)

    override fun invoke(): Flow<List<DEquivalentDomains>> = sharedFlow
}
