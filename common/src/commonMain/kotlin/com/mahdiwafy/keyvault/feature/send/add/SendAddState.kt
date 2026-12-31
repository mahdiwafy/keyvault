package com.mahdiwafy.keyvault.feature.send.add

import com.mahdiwafy.keyvault.feature.editor.EditorState
import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import com.mahdiwafy.keyvault.feature.editor.model.EditorOwnership
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import com.mahdiwafy.keyvault.presentation.editor.EditorAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class SendAddState(
    val title: String = "",
    val ownership: Ownership,
    val sideEffects: SideEffects = SideEffects(),
    val actions: List<EditorAction> = emptyList(),
    val items: List<EditorItem> = emptyList(),
    val editor: EditorState = EditorState(),
    val onSave: (() -> Unit)? = null,
) {
    data class SideEffects(
        val filePickerIntentFlow: Flow<FilePickerIntent<*>> = emptyFlow(),
    )

    data class Ownership(
        val data: Data,
        val ui: EditorOwnership,
    ) {
        data class Data(
            val accountId: String?,
        )
    }
}
