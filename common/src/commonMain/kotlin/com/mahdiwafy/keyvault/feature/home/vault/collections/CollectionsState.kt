package com.mahdiwafy.keyvault.feature.home.vault.collections

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.collections.immutable.ImmutableList

/**
 * @author Wafy
 */
@Immutable
data class CollectionsState(
    val selection: Selection? = null,
    val content: Loadable<Content> = Loadable.Loading,
    val onAdd: (() -> Unit)? = null,
) {
    @Immutable
    data class Content(
        val title: Title,
        val items: ImmutableList<Item>,
    ) {
        @Immutable
        data class Title(
            val title: String? = null,
            val subtitle: String? = null,
        )

        @Immutable
        sealed interface Item {
            val key: String

            @Immutable
            data class Section(
                override val key: String,
                val text: String? = null,
            ) : Item

            @Immutable
            data class Collection(
                override val key: String,
                val title: String,
                val shapeState: Int = ShapeState.ALL,
                val ciphers: Int,
                val selecting: Boolean,
                val selected: Boolean,
                val organization: DOrganization?,
                val icon: ImageVector? = null,
                val onViewItemsClick: (() -> Unit)? = null,
                val actions: ImmutableList<ContextItem>,
                val onClick: (() -> Unit)?,
                val onLongClick: (() -> Unit)?,
            ) : Item, GroupableShapeItem<Collection> {
                override fun withShape(shape: Int) = copy(shapeState = shape)
            }
        }
    }
}
