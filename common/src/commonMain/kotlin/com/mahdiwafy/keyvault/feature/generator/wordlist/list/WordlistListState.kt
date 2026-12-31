package com.mahdiwafy.keyvault.feature.generator.wordlist.list

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemState
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemIcon
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow

@Immutable
data class WordlistListState(
    val content: Loadable<Either<Throwable, Content>>,
) {
    @Immutable
    data class Content(
        val revision: Int,
        val items: ImmutableList<Item>,
        val selection: Selection?,
        val primaryActions: ImmutableList<ContextItem>,
        /** Opens the add dialog with the dropped file selected. */
        val onFileDrop: ((FilePickerResult) -> Unit)? = null,
    ) {
        companion object
    }

    @Stable
    data class Item(
        val key: String,
        val title: String,
        val counter: String,
        val icon: VaultItemIcon,
        val wordlistId: Long,
        val accentLight: Color,
        val accentDark: Color,
        val shapeState: Int = ShapeState.ALL,
        val selectableState: StateFlow<SelectableItemState>,
        val onClick: () -> Unit,
    ) : GroupableShapeItem<Item> {
        override fun withShape(shape: Int) = copy(shapeState = shape)
    }
}