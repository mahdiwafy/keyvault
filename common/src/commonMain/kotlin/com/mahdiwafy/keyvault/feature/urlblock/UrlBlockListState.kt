package com.mahdiwafy.keyvault.feature.urlblock

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.attachments.SelectableItemState
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemIcon
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow

@Immutable
data class UrlBlockListState(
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

    @Stable
    data class Item(
        val key: String,
        val title: String,
        val text: String,
        val uri: AnnotatedString,
        val mode: AnnotatedString,
        /** What the rule blocks, or `null` for a rule that blocks autofill and saving. */
        val scope: AnnotatedString? = null,
        val shapeState: Int = ShapeState.ALL,
        val icon: VaultItemIcon,
        val accentLight: Color,
        val accentDark: Color,
        val active: Boolean,
        val dropdown: ImmutableList<ContextItem>,
        val selectableState: StateFlow<SelectableItemState>,
    ) : GroupableShapeItem<Item> {
        override fun withShape(shape: Int) = copy(shapeState = shape)
    }
}