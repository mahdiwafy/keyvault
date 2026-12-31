package com.mahdiwafy.keyvault.feature.send.add

import com.mahdiwafy.keyvault.common.service.editor.DraftTarget
import com.mahdiwafy.keyvault.common.service.editor.EditorDraftStore
import com.mahdiwafy.keyvault.feature.editor.EditorDraft
import com.mahdiwafy.keyvault.feature.editor.openEditorDraft
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope

internal suspend fun RememberStateFlowScope.openSendDraft(
    args: SendAddRoute.Args,
    drafts: EditorDraftStore,
): EditorDraft? = args.initialValue?.takeIf { args.ownershipRo }?.let { item ->
    val kind = "${item.type.name}:${item.file?.id.orEmpty()}"
    openEditorDraft(drafts, DraftTarget(item.accountId, kind, sendId = item.id))
}
