package com.mahdiwafy.keyvault.feature.home.vault.organizations

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.Selection
import com.mahdiwafy.keyvault.common.model.AccentColors
import kotlinx.collections.immutable.ImmutableList

/**
 * @author Wafy
 */
@Immutable
data class OrganizationsState(
    val selection: Selection? = null,
    val content: Loadable<Content> = Loadable.Loading,
    val onAdd: (() -> Unit)? = null,
) {
    @Immutable
    data class Content(
        val items: ImmutableList<Item>,
    ) {
        @Immutable
        data class Item(
            val key: String,
            val title: String,
            val ciphers: Int,
            val selecting: Boolean,
            val selected: Boolean,
            val shapeState: Int = ShapeState.ALL,
            val accentColors: AccentColors,
            val icon: ImageVector? = null,
            val onViewItemsClick: (() -> Unit)? = null,
            val actions: ImmutableList<ContextItem>,
            val onClick: (() -> Unit)?,
            val onLongClick: (() -> Unit)?,
        ) : GroupableShapeItem<Item> {
            override fun withShape(shape: Int) = copy(shapeState = shape)
        }
    }
}
