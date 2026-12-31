package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.feature.home.vault.search.sort.AlphabeticalSort

data class DGeneratorWord(
    val id: String? = null,
    val word: String,
) : Comparable<DGeneratorWord> {
    override fun compareTo(other: DGeneratorWord): Int {
        return AlphabeticalSort.compareStr(word, other.word)
    }
}
