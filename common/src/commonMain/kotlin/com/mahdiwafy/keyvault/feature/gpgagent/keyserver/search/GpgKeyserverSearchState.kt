package com.mahdiwafy.keyvault.feature.gpgagent.keyserver.search

import androidx.compose.runtime.Immutable
import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.DGpgKeyserverResult
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.search.list.SearchListContent
import com.mahdiwafy.keyvault.feature.search.list.SearchListFilter
import com.mahdiwafy.keyvault.feature.search.list.SearchListState
import com.mahdiwafy.keyvault.ui.ContextItem
import kotlinx.coroutines.flow.StateFlow

data class GpgKeyserverSearchState(
    val keyserverUrl: String,
    override val filter: StateFlow<SearchListFilter>,
    override val content: Either<Throwable, SearchListContent<Item>>,
    val onScanned: (String) -> Unit,
) : SearchListState<GpgKeyserverSearchState.Item> {
    @Immutable
    data class Item(
        val key: String,
        val shapeState: Int = ShapeState.ALL,
        val title: String,
        val description: String,
        val dropdown: List<ContextItem>,
        val result: DGpgKeyserverResult,
    ) : GroupableShapeItem<Item> {
        override fun withShape(shape: Int) = copy(shapeState = shape)
    }
}
