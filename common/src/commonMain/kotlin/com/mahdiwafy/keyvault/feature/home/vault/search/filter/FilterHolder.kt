package com.mahdiwafy.keyvault.feature.home.vault.search.filter

import com.mahdiwafy.keyvault.common.model.DFilter
import com.mahdiwafy.keyvault.common.model.filterRevision
import com.mahdiwafy.keyvault.common.model.toCipherFilter

@kotlinx.serialization.Serializable
data class FilterHolder(
    val state: Map<String, Set<DFilter.Primitive>>,
) {
    val filter by lazy { state.toCipherFilter() }

    val activeFilter: DFilter?
        get() = if (state.isEmpty()) null else filter

    val id: Int = state.filterRevision { it.key }
}
