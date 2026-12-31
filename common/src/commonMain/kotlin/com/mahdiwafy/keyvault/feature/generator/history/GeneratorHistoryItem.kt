package com.mahdiwafy.keyvault.feature.generator.history

import androidx.compose.runtime.Immutable
import arrow.optics.optics
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemState
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlinx.collections.immutable.PersistentList
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Immutable
@optics
sealed interface GeneratorHistoryItem {
    companion object

    val id: String

    @Immutable
    data class Section(
        override val id: String = Uuid.random().toString(),
        val text: String? = null,
        val caps: Boolean = true,
    ) : GeneratorHistoryItem {
        companion object
    }

    @Immutable
    data class Value(
        override val id: String,
        val title: String,
        val text: String,
        val type: Type?,
        val createdDate: Instant,
        val shapeState: Int = ShapeState.ALL,
        /**
         * List of the callable actions appended
         * to the item.
         */
        val dropdown: PersistentList<ContextItem>,
        val selectableState: StateFlow<SelectableItemState>,
    ) : GeneratorHistoryItem, GroupableShapeItem<Value> {
        companion object;

        enum class Type {
            PASSWORD,
            USERNAME,
            EMAIL,
            EMAIL_RELAY,
            SSH_KEY,
            GPG_KEY,
        }

        override fun withShape(shape: Int) = copy(shapeState = shape)
    }
}
