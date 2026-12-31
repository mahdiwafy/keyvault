package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DGeneratorWordlist
import com.mahdiwafy.keyvault.common.service.wordlist.repo.GeneratorWordlistRepository
import com.mahdiwafy.keyvault.common.usecase.GetWordlists
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetWordlistsImpl(
    private val generatorWordlistRepository: GeneratorWordlistRepository,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetWordlists {
    override fun invoke(): Flow<List<DGeneratorWordlist>> = generatorWordlistRepository
        .get()
        .map { list ->
            list
                .sorted()
        }
        .flowOn(dispatcher)
}
