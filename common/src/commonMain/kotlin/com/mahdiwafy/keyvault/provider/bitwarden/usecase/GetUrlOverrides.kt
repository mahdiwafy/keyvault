package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DGlobalUrlOverride
import com.mahdiwafy.keyvault.common.service.urloverride.UrlOverrideRepository
import com.mahdiwafy.keyvault.common.usecase.GetUrlOverrides
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetUrlOverridesImpl(
    private val urlOverrideRepository: UrlOverrideRepository,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetUrlOverrides {
    override fun invoke(): Flow<List<DGlobalUrlOverride>> = urlOverrideRepository
        .get()
        .map { list ->
            list
                .sorted()
        }
        .flowOn(dispatcher)
}
