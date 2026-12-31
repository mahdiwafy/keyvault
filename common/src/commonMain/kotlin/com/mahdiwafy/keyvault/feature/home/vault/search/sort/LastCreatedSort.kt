package com.mahdiwafy.keyvault.feature.home.vault.search.sort

import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItem2
import com.mahdiwafy.keyvault.platform.parcelize.LeIgnoredOnParcel
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@LeParcelize
@Serializable
object LastCreatedSort : Sort, PureSort {
    private object LastCreatedRawComparator : Comparator<VaultItem2.Item> {
        override fun compare(
            a: VaultItem2.Item,
            b: VaultItem2.Item,
        ): Int = compareValues(b.createdDate, a.createdDate)
    }

    @LeIgnoredOnParcel
    @Transient
    override val id: String = "last_created"

    @LeIgnoredOnParcel
    private val comparator = LastCreatedRawComparator
        .thenBy(AlphabeticalSort) { it }

    override fun compare(
        a: VaultItem2.Item,
        b: VaultItem2.Item,
    ): Int = comparator.compare(a, b)
}
