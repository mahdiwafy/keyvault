package com.mahdiwafy.keyvault.feature.confirmation.folder

import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel

data class FolderConfirmationState(
    val content: Loadable<Content> = Loadable.Loading,
    val onDeny: (() -> Unit)? = null,
    val onConfirm: (() -> Unit)? = null,
) {
    data class Content(
        val items: List<Item>,
        val new: TextFieldModel?,
    ) {
        data class Item(
            val key: String,
            val title: String,
            val selected: Boolean,
            val icon: ImageVector? = null,
            val onClick: (() -> Unit)?,
        )
    }
}
