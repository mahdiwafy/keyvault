package com.mahdiwafy.keyvault.feature.privilegedapp

import androidx.compose.runtime.Immutable
import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemState
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow

@Immutable
data class PrivilegedAppListState(
    val content: Loadable<Either<Throwable, Content>>,
) {
    @Immutable
    data class Content(
        val revision: Int,
        val items: ImmutableList<Item>,
        val selection: Selection?,
        val primaryAction: (() -> Unit)?,
    ) {
        companion object
    }

    @Immutable
    sealed interface Item {
        val key: String

        @Immutable
        data class Section(
            override val key: String,
            val name: String,
        ) : Item

        @Immutable
        data class Content(
            override val key: String,
            val shapeState: Int = ShapeState.ALL,
            val title: String,
            val cert: String,
            val dropdown: ImmutableList<ContextItem>,
            val selectableState: StateFlow<SelectableItemState>,
        ) : Item, GroupableShapeItem<Content> {
            override fun withShape(shape: Int) = copy(shapeState = shape)
        }
    }
}