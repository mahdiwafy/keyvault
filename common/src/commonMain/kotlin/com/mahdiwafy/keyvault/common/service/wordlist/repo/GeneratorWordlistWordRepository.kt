package com.mahdiwafy.keyvault.common.service.wordlist.repo

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGeneratorWord
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BaseRepository
import kotlinx.coroutines.flow.Flow

interface GeneratorWordlistWordRepository : BaseRepository<DGeneratorWord> {
    fun getWords(
        wordlistId: Long,
    ): Flow<List<String>>

    /** Returns the [words] that the wordlist [wordlistId] holds. */
    fun getExistingWords(
        wordlistId: Long,
        words: Collection<String>,
    ): IO<Set<String>>

    fun removeAll(): IO<Unit>

    fun removeByIds(
        ids: Set<String>,
    ): IO<Unit>
}
