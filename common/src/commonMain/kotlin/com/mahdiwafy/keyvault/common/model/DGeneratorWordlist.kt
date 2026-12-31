package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.feature.home.vault.search.sort.AlphabeticalSort
import kotlin.time.Instant

data class DGeneratorWordlist(
    val idRaw: Long,
    val name: String,
    val wordCount: Long,
    val createdDate: Instant,
) : Comparable<DGeneratorWordlist> {
    val id = idRaw.toString()

    val accentColor = run {
        val colors = generateAccentColors(name)
        colors
    }

    override fun compareTo(other: DGeneratorWordlist): Int {
        return AlphabeticalSort.compareStr(name, other.name)
    }
}
