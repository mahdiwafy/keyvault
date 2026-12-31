package com.mahdiwafy.keyvault.feature.attachments.util

import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.fileName
import com.mahdiwafy.keyvault.common.model.fileSize
import com.mahdiwafy.keyvault.feature.attachments.model.AttachmentItem
import com.mahdiwafy.keyvault.feature.filepicker.humanReadableByteCountSI
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.selection.SelectionHandle
import com.mahdiwafy.keyvault.ui.selection.selectableState
import kotlinx.coroutines.flow.MutableStateFlow

fun RememberStateFlowScope.createPendingAttachmentItem(
    attachment: DSecret.Attachment.Local,
    selectionHandle: SelectionHandle,
): AttachmentItem {
    val fileName = attachment.fileName()
    val fileExt = attachment.fileName()
    val fileSize = attachment
        .fileSize()
        ?.let(::humanReadableByteCountSI)

    val statusState = MutableStateFlow<AttachmentItem.Status>(
        value = AttachmentItem.Status.PendingUpload,
    )
    val actionsState = MutableStateFlow(
        value = emptyList<ContextItem>(),
    )
    return AttachmentItem(
        key = "attachment.${attachment.id}",
        name = fileName,
        extension = fileExt,
        size = fileSize,
        statusState = statusState,
        actionsState = actionsState,
        selectableState = selectionHandle.selectableState(attachment.id),
    )
}
