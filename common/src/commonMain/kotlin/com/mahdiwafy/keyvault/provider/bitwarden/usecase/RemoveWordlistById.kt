package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.wordlist.repo.GeneratorWordlistRepository
import com.mahdiwafy.keyvault.common.usecase.RemoveWordlistById

/**
 * @author Wafy
 */
class RemoveWordlistByIdImpl(
    private val generatorWordlistRepository: GeneratorWordlistRepository,
) : RemoveWordlistById {
    override fun invoke(
        wordlistIds: Set<Long>,
    ): IO<Unit> = generatorWordlistRepository
        .removeByIds(wordlistIds)
}
