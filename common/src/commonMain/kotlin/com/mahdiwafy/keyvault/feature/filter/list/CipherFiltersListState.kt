package com.mahdiwafy.keyvault.feature.filter.list

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.AnnotatedString
import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.DCipherFilter
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemState
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemIcon
import com.mahdiwafy.keyvault.feature.search.list.SearchListContent
import com.mahdiwafy.keyvault.feature.search.list.SearchListFilter
import com.mahdiwafy.keyvault.feature.search.list.SearchListState
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.coroutines.flow.StateFlow

data class CipherFiltersListState(
    override val filter: StateFlow<SearchListFilter>,
    val selection: StateFlow<Selection?>,
    override val content: Either<Throwable, SearchListContent<Item>>,
) : SearchListState<CipherFiltersListState.Item> {
    @Immutable
    data class Item(
        val key: String,
        val icon: VaultItemIcon,
        val shapeState: Int = ShapeState.ALL,
        val name: AnnotatedString,
        val data: DCipherFilter,
        val selectableState: StateFlow<SelectableItemState>,
        val onClick: () -> Unit,
    ) : GroupableShapeItem<Item> {
        override fun withShape(shape: Int) = copy(shapeState = shape)
    }
}
