package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DGeneratorEmailRelay
import com.mahdiwafy.keyvault.common.service.relays.repo.GeneratorEmailRelayRepository
import com.mahdiwafy.keyvault.common.usecase.GetEmailRelays
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetEmailRelaysImpl(
    private val generatorEmailRelayRepository: GeneratorEmailRelayRepository,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetEmailRelays {
    companion object {
        private const val TAG = "GetAccounts.bitwarden"
    }

    override fun invoke(): Flow<List<DGeneratorEmailRelay>> = generatorEmailRelayRepository
        .get()
        .map { list ->
            list
                .sorted()
        }
        .flowOn(dispatcher)
}
