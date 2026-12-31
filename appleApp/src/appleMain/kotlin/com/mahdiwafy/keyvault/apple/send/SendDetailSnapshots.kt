package com.mahdiwafy.keyvault.apple.send

import com.mahdiwafy.keyvault.apple.model.buildVaultItemSnapshots
import com.mahdiwafy.keyvault.apple.model.toHeaderActionSnapshots
import com.mahdiwafy.keyvault.apple.model.detailItemStateFlows
import com.mahdiwafy.keyvault.apple.model.detailTotpSnapshots
import com.mahdiwafy.keyvault.common.usecase.GetTotpCodeWithOffset
import com.mahdiwafy.keyvault.feature.send.view.SendViewState
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Rebuilds the detail when its rows or actions change, independently of countdown ticks. */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun Flow<SendViewState>.sendDetailSnapshots(
    leContext: LeContext,
): Flow<Pair<SendDetailSnapshot, SendDetailActions>> = flatMapLatest { state ->
    val content = state.content as? SendViewState.Content.Cipher
    val innerFlows = content?.items.orEmpty().detailItemStateFlows()
    val updates = if (innerFlows.isEmpty()) {
        flowOf(Unit)
    } else {
        combine(innerFlows) { Unit }
    }
    updates.map {
        val actionHandlers = LinkedHashMap<String, () -> Unit>()
        val snapshot = buildSendDetailSnapshot(state, leContext, actionHandlers)
        val actions = SendDetailActions(actionHandlers, content?.onCopy, content?.onShare, content?.onEdit)
        snapshot to actions
    }
}

/** The badge channel, shared with cipher details and keyed to the current Send. */
internal fun Flow<SendViewState>.sendDetailTotp(
    getTotpCode: GetTotpCodeWithOffset,
): Flow<SendDetailTotpSnapshot?> = map { state ->
    val content = state.content as? SendViewState.Content.Cipher
    content?.data?.id to content?.items.orEmpty()
}.detailTotpSnapshots(getTotpCode, ::SendDetailTotpSnapshot)

private suspend fun buildSendDetailSnapshot(
    state: SendViewState,
    leContext: LeContext,
    actionHandlers: LinkedHashMap<String, () -> Unit>,
): SendDetailSnapshot {
    return when (val content = state.content) {
        is SendViewState.Content.Cipher -> {
            val data = content.data
            val items = buildVaultItemSnapshots(
                items = content.items,
                leContext = leContext,
                actionHandlers = actionHandlers,
            )

            val headerActions = content.actions
                .filterIsInstance<FlatItemAction>()
                .toHeaderActionSnapshots("send", leContext, actionHandlers)

            SendDetailSnapshot(
                sendId = data.id,
                title = data.name,
                typeIcon = data.type.name,
                canCopy = content.onCopy != null,
                canShare = content.onShare != null,
                canEdit = content.onEdit != null,
                isLoading = false,
                notFound = false,
                actions = headerActions,
                items = items,
            )
        }

        is SendViewState.Content.NotFound ->
            SendDetailSnapshot.empty.copy(notFound = true)

        is SendViewState.Content.Loading ->
            SendDetailSnapshot.empty.copy(isLoading = true)
    }
}
