package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.create.CreateRequest
import com.mahdiwafy.keyvault.common.model.icon.EntryImage
import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon
import com.mahdiwafy.keyvault.feature.auth.common.SwitchFieldModel
import com.mahdiwafy.keyvault.feature.confirmation.organization.FolderInfo
import com.mahdiwafy.keyvault.feature.editor.EditorState
import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import com.mahdiwafy.keyvault.feature.editor.model.EditorOwnership
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.presentation.editor.EditorAction
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.SimpleNote
import kotlinx.coroutines.flow.Flow

/**
 * @author Wafy
 */
data class AddState(
    val title: String = "",
    val favourite: SwitchFieldModel,
    val iconPicker: IconPicker? = null,
    val ownership: Ownership,
    val merge: Merge? = null,
    val fileDrag: FileDrag? = null,
    val sideEffects: SideEffects,
    val actions: List<EditorAction> = emptyList(),
    val items: List<EditorItem> = emptyList(),
    val editor: EditorState = EditorState(),
    val onSave: (() -> Unit)? = null,
) {
    data class IconPicker(
        val selected: VaultEntryIcon,
        val onOpen: () -> Unit,
        val onSelect: (VaultEntryIcon) -> Unit,
        val image: EntryImage?,
        val images: List<EntryImage>,
        val onSelectImage: (EntryImage) -> Unit,
        val onChooseImage: () -> Unit,
    )

    data class FileDrag(
        val anchorItemId: String,
        val text: String,
        val onFilesDrop: (List<FilePickerResult>) -> Unit,
    )

    data class SideEffects(
        val filePickerIntentFlow: Flow<FilePickerIntent<*>>,
    ) {
        companion object
    }

    data class Ownership(
        val data: Data,
        val ui: EditorOwnership,
    ) {
        data class Data(
            val accountId: String?,
            val folderId: FolderInfo,
            val organizationId: String?,
            val collectionIds: Set<String>,
        )
    }

    data class Merge(
        val ciphers: List<DSecret>,
        val note: SimpleNote?,
        val postAction: CreateRequest.Merge.PostAction?,
        val onChangePostAction: ((CreateRequest.Merge.PostAction?) -> Unit)? = null,
    )
}

val mergePostActions = listOf(null) + CreateRequest.Merge.PostAction.entries

fun CreateRequest.Merge.PostAction?.mergeActionTitle() = when (this) {
    null -> Res.string.additem_merge_keep_origin_ciphers_title
    CreateRequest.Merge.PostAction.TRASH -> Res.string.additem_merge_remove_origin_ciphers_title
    CreateRequest.Merge.PostAction.ARCHIVE -> Res.string.additem_merge_archive_origin_ciphers_title
}
