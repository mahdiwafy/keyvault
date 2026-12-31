package com.mahdiwafy.keyvault.feature.apppicker

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.AnnotatedString
import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.apppicker.model.AppPickerSortItem
import com.mahdiwafy.keyvault.feature.favicon.AppIconUrl
import com.mahdiwafy.keyvault.feature.search.list.SearchListContent
import com.mahdiwafy.keyvault.feature.search.list.SearchListFilter
import com.mahdiwafy.keyvault.feature.search.list.SearchListState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow

data class AppPickerState(
    override val filter: StateFlow<SearchListFilter>,
    val sort: StateFlow<Sort>,
    override val content: Either<Throwable, SearchListContent<Item>>,
) : SearchListState<AppPickerState.Item> {
    @Immutable
    data class Sort(
        val sort: ImmutableList<AppPickerSortItem>,
        val clearSort: (() -> Unit)? = null,
    ) {
        companion object
    }

    @Immutable
    data class Item(
        val key: String,
        val icon: AppIconUrl,
        val name: AnnotatedString,
        val shapeState: Int = ShapeState.ALL,
        val text: String,
        val system: Boolean,
        val onClick: (() -> Unit)? = null,
    ) : GroupableShapeItem<Item> {
        override fun withShape(shape: Int) = copy(shapeState = shape)
    }
}
