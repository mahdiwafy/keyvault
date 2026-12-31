package com.mahdiwafy.keyvault.feature.home.vault.folders

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * @author Wafy
 */
@Immutable
data class FoldersState(
    val title: String? = null,
    val text: String? = null,
    val selection: Selection? = null,
    val content: Loadable<Content> = Loadable.Loading,
    val onRename: (() -> Unit)? = null,
    val actions: ImmutableList<ContextItem> = persistentListOf(),
    val onAdd: (() -> Unit)? = null,
) {
    @Immutable
    data class Content(
        val items: ImmutableList<Item>,
        val ciphers: Ciphers? = null,
        val missing: Boolean = false,
    ) {
        @Immutable
        data class Ciphers(
            val count: Int,
            val onClick: () -> Unit,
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
            data class Folder(
                override val key: String,
                val title: String,
                val shapeState: Int = ShapeState.ALL,
                val text: String? = null,
                val ciphers: Int,
                val folders: Int,
                val selecting: Boolean,
                val selected: Boolean,
                val synced: Boolean,
                val failed: Boolean,
                val hasChildren: Boolean = false,
                val icon: ImageVector? = null,
                val onViewItemsClick: (() -> Unit)? = null,
                val actions: ImmutableList<ContextItem>,
                val onClick: (() -> Unit)?,
                val onLongClick: (() -> Unit)?,
            ) : Item, GroupableShapeItem<Folder> {
                override fun withShape(shape: Int) = copy(shapeState = shape)
            }
        }
    }
}
