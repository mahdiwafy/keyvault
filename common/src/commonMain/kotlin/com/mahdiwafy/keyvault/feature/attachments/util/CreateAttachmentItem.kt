package com.mahdiwafy.keyvault.feature.attachments.util

import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineEntity
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentStatus
import com.mahdiwafy.keyvault.common.service.download.DownloadInfoEntity
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AttachmentsOfflineAll
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.fileName
import com.mahdiwafy.keyvault.common.model.fileSize
import com.mahdiwafy.keyvault.common.service.download.DownloadManager
import com.mahdiwafy.keyvault.common.usecase.CanPreviewAttachment
import com.mahdiwafy.keyvault.common.util.flow.persistingStateIn
import com.mahdiwafy.keyvault.feature.attachments.FooStatus
import com.mahdiwafy.keyvault.feature.attachments.LaunchViewCipherData
import com.mahdiwafy.keyvault.feature.attachments.foo
import com.mahdiwafy.keyvault.feature.attachments.model.AttachmentItem
import com.mahdiwafy.keyvault.feature.attachments.model.AttachmentOffline
import com.mahdiwafy.keyvault.feature.attachments.model.AttachmentOfflineActions
import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRouteFactory
import com.mahdiwafy.keyvault.feature.attachmentpreview.createAttachmentPreviewRouteOrNull
import com.mahdiwafy.keyvault.feature.filepicker.humanReadableByteCountSI
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.screen.verify
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.ui.selection.SelectionHandle
import com.mahdiwafy.keyvault.ui.selection.selectableState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Reads the setting that keeps attachments offline once for the
 * screen, so that its attachment items share one subscription.
 */
fun RememberStateFlowScope.attachmentOfflineAllFlow(
    offline: AttachmentOffline,
): Flow<AttachmentsOfflineAll> = offline.getPolicy()
    .shareInScreenScope()

suspend fun RememberStateFlowScope.createAttachmentItem(
    attachment: DSecret.Attachment,
    vaultViewRouteFactory: VaultViewRouteFactory,
    tag: DownloadInfoEntity.AttachmentDownloadTag,
    selectionHandle: SelectionHandle,
    sharingScope: CoroutineScope,
    launchViewCipherData: LaunchViewCipherData?,
    downloadManager: DownloadManager,
    canPreviewAttachment: CanPreviewAttachment,
    attachmentPreviewRouteFactory: AttachmentPreviewRouteFactory,
    downloadIo: IO<Unit>,
    removeIo: IO<Unit>,
    verify: ((() -> Unit) -> Unit)? = null,
    offline: AttachmentOffline,
    /** From [attachmentOfflineAllFlow] of the screen. */
    offlineAll: Flow<AttachmentsOfflineAll>,
): AttachmentItem {
    val fileName = attachment.fileName()
    val fileExt = attachment.fileName()
    val fileSize = attachment
        .fileSize()
        ?.let(::humanReadableByteCountSI)

    val downloadStatusState = downloadManager
        .statusByTag(tag)
        .map { downloadStatus ->
            AttachmentItem.Status.of(
                downloadStatus = downloadStatus,
            )
        }
        .persistingStateIn(
            scope = sharingScope,
            started = SharingStarted.WhileSubscribed(1000L),
        )
    val offlineTag = AttachmentOfflineEntity.Tag(
        localCipherId = tag.localCipherId,
        attachmentId = tag.attachmentId,
    )
    val offlineStatusState = offline
        .getStatus(offlineTag)
        .persistingStateIn(
            scope = sharingScope,
            started = SharingStarted.WhileSubscribed(1000L),
        )
    val previewRoute = createAttachmentPreviewRouteOrNull(
        localCipherId = tag.localCipherId,
        remoteCipherId = tag.remoteCipherId,
        attachment = attachment,
        canPreviewAttachment = canPreviewAttachment,
        attachmentPreviewRouteFactory = attachmentPreviewRouteFactory,
    )
    val preview = previewRoute?.let { route ->
        AttachmentItem.Preview(
            onClick = {
                val action = {
                    val intent = NavigationIntent.NavigateToRoute(
                        route = route,
                    )
                    navigate(intent)
                }
                if (verify != null) {
                    verify(action)
                } else {
                    action()
                }
            },
        )
    }
    val pinOfflineIo = offline.pin(offlineTag)
    val unpinOfflineIo = offline.unpin(offlineTag)
    val retryOfflineIo = offline.retry(offlineTag)
    val actionsOfflineStatusFlow = offlineStatusState
        .map { status ->
            // The actions do not depend on the progress.
            if (status is OfflineAttachmentStatus.Saving) {
                OfflineAttachmentStatus.Saving()
            } else {
                status
            }
        }
        .distinctUntilChanged()
    // The setting covers only the synced attachments
    // up to its maximum size.
    val offlineAllSize = (attachment as? DSecret.Attachment.Remote)?.size
    val actionsOfflineAllFlow = offlineAll
        .map { all -> offlineAllSize != null && all.covers(offlineAllSize) }
        .distinctUntilChanged()
    val actionsState = combine(
        downloadStatusState
            .map { attachmentStatus ->
                FooStatus.of(
                    attachmentStatus = attachmentStatus,
                )
            }
            .distinctUntilChanged(),
        actionsOfflineStatusFlow,
        actionsOfflineAllFlow,
    ) { actionsStatus, offlineStatus, offlineAll ->
        val actions = foo(
            translatorScope = this,
            vaultViewRouteFactory = vaultViewRouteFactory,
            fileName = fileName,
            launchViewCipherData = launchViewCipherData,
            previewRoute = previewRoute,
            status = actionsStatus,
            downloadIo = downloadIo,
            removeIo = removeIo,
            offline = AttachmentOfflineActions(
                status = offlineStatus,
                pin = pinOfflineIo,
                unpin = unpinOfflineIo,
                retry = retryOfflineIo,
                byAll = offlineAll,
            ),
            navigate = ::navigate,
        ).verify(verify)
        actions
    }
        .persistingStateIn(
            scope = sharingScope,
            started = SharingStarted.WhileSubscribed(1000L),
        )
    return AttachmentItem(
        key = "attachment.${attachment.id}",
        name = fileName,
        extension = fileExt,
        size = fileSize,
        statusState = downloadStatusState,
        actionsState = actionsState,
        selectableState = selectionHandle.selectableState(attachment.id),
        preview = preview,
        offlineState = offlineStatusState,
    )
}
