package com.mahdiwafy.keyvault.feature.send.search

import com.mahdiwafy.keyvault.feature.home.vault.search.sort.AlphabeticalSort
import com.mahdiwafy.keyvault.feature.send.SendItem
import com.mahdiwafy.keyvault.platform.parcelize.LeIgnoredOnParcel
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@LeParcelize
@Serializable
object AlphabeticalSendSort : SendSort {
    @LeIgnoredOnParcel
    @Transient
    override val id: String = "alphabetical"

    override fun compare(
        a: SendItem.Item,
        b: SendItem.Item,
    ): Int = kotlin.run {
        val aTitle = a.title.text
        val bTitle = b.title.text
        AlphabeticalSort.compareStr(aTitle, bTitle)
    }
}
