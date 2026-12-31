package com.mahdiwafy.keyvault.feature.send.search.filter

import com.mahdiwafy.keyvault.common.model.DSendFilter
import com.mahdiwafy.keyvault.common.model.filterRevision
import com.mahdiwafy.keyvault.common.model.groupedFilter

@kotlinx.serialization.Serializable
data class FilterSendHolder(
    val state: Map<String, Set<DSendFilter.Primitive>>,
) {
    val filter by lazy { state.groupedFilter(or = DSendFilter::Or, and = DSendFilter::And) }

    val activeFilter: DSendFilter?
        get() = if (state.isEmpty()) null else filter

    val id: Int = state.filterRevision { it.key }
}
