package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import com.mahdiwafy.keyvault.common.service.urlblock.UrlBlockRepository
import com.mahdiwafy.keyvault.common.usecase.GetUrlBlocks
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

/**
 * @author Wafy
 */
class GetUrlBlocksImpl(
    private val urlBlockRepository: UrlBlockRepository,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetUrlBlocks {
    private val sharedFlow = urlBlockRepository
        .get()
        .map { list ->
            list
                .sorted()
        }
        .flowOn(dispatcher)
        .shareIn(
            scope = GlobalScope,
            started = SharingStarted.WhileSubscribed(5000L, replayExpirationMillis = 0),
            replay = 1,
        )

    override fun invoke(): Flow<List<DGlobalUrlBlock>> = sharedFlow
}
