package com.mahdiwafy.keyvault.feature.send.add

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.create.SendVersion
import com.mahdiwafy.keyvault.common.model.firstOrNull
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.common.model.titleH
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.util.flow.EventFlow
import com.mahdiwafy.keyvault.feature.editor.EditorController
import com.mahdiwafy.keyvault.feature.editor.EditorState
import com.mahdiwafy.keyvault.feature.editor.keyboard.editorSaveShortcuts
import com.mahdiwafy.keyvault.feature.editor.saveAction
import com.mahdiwafy.keyvault.feature.editor.titleItem
import com.mahdiwafy.keyvault.feature.filepicker.DroppedFileCopies
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import com.mahdiwafy.keyvault.feature.filepicker.droppedFileCopies
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.navigation.state.translate
import com.mahdiwafy.keyvault.presentation.editor.EditorAction
import com.mahdiwafy.keyvault.res.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

@Composable
fun produceSendAddScreenState(
    args: SendAddRoute.Args,
): Loadable<SendAddState> {
    val scope = currentKoinScope()
    return produceScreenState(
        key = "send_add",
        initial = Loadable.Loading,
        args = arrayOf(args, scope),
    ) {
        val states = sendAddStateProducer(args, scope.sendEditorDependencies()).shareInScreenScope()
        editorSaveShortcuts(onSave = states.map { it.getOrNull()?.onSave })
        states
    }
}

suspend fun RememberStateFlowScope.sendAddStateProducer(
    args: SendAddRoute.Args,
    dependencies: SendEditorDependencies,
): Flow<Loadable<SendAddState>> = with(dependencies) {
    val filePickerEvents = EventFlow<FilePickerIntent<*>>()
    val title = translate(
        if (args.ownershipRo) Res.string.addsend_header_edit_title else Res.string.addsend_header_new_title,
    )
    val (ownership, ownershipFlow) = produceOwnershipFlow(args, getAccounts, getProfiles, getCiphers)
    val draft = openSendDraft(args, drafts)
    val form = SendForm(this@sendAddStateProducer, args, ownership.stateSink, draft)
    val editor = form.editor(getSends, writableAccount(args.initialValue?.accountId))
    val droppedFiles = droppedFileCopies(fileService)
    val content = when (args.type) {
        DSend.Type.Text -> produceTextSection(form)
        DSend.Type.File -> produceFileSection(form, args, filePickerEvents, droppedFiles)
        DSend.Type.Item, DSend.Type.None -> emptyList()
    }
    val replacement = if (args.type == DSend.Type.File && args.initialValue != null) {
        val fresh = args.copy(initialValue = null, selectedFile = null)
        produceFileSection(form, fresh, filePickerEvents, droppedFiles)
    } else null
    val options = produceOptionsSection(
        form, args, getMarkdown().first(), dateFormatter, premiumFlow(ownershipFlow, getProfiles),
        editor.state.map { it.validation }.distinctUntilChanged(),
    )
    val titleItem = titleItem(form.controls, SendFields.title, translate(args.type.titleH()))
    combine(
        sendActions(form),
        ownershipFlow,
        editor.state,
        options,
    ) { actions, owner, status, items ->
        val ready = owner.ui.account?.items?.any { !it.stub } == true
        val visible = !status.checking && !status.unavailable && status.retry == null
        val body = replacement?.takeIf { status.needsFilePicker() } ?: content
        val state = SendAddState(
            title = title,
            ownership = owner,
            sideEffects = SendAddState.SideEffects(filePickerIntentFlow = filePickerEvents),
            actions = if (visible) actions else emptyList(),
            items = if (visible) listOf(titleItem) + body + items else emptyList(),
            editor = status,
            onSave = saveAction(status, ready, confirmation, Res.string.editor_copy_send) {
                submitSend(args, dependencies, editor, droppedFiles, draft?.lease?.token, status, owner.data.accountId)
            },
        )
        Loadable.Ok(state)
    }
}

private fun EditorState.needsFilePicker() = deleted != null || changes.any { it.id == "file.uri" }

private fun SendEditorDependencies.writableAccount(id: String?) =
    combine(getCanWrite(), getAccounts()) { write, accounts ->
        write && accounts.any { it.id.id == id }
    }.distinctUntilChanged()

private fun RememberStateFlowScope.submitSend(
    args: SendAddRoute.Args,
    dependencies: SendEditorDependencies,
    editor: EditorController<SendInput, SendVersion>,
    files: DroppedFileCopies,
    lease: String?,
    status: EditorState,
    accountId: String?,
) {
    val copy = status.deleted
    editor.submit(
        lease = files::lease,
        capture = { Unit },
        copy = copy,
        write = { input, version, _ ->
            val target = args.initialValue?.id?.takeIf { args.ownershipRo && copy == null }
            val request = input.request(args.type, version).copy(draftLease = lease, copyOfDeleted = copy)
            dependencies.addSend(mapOf(target to request))()
        },
        onSaved = { ids, _ ->
            val intents = mutableListOf<NavigationIntent>(NavigationIntent.PopById(screenId, false))
            if (args.behavior.launchEditedCipher) {
                val route = dependencies.sendViewRouteFactory.create(
                    sendId = ids.first(),
                    accountId = requireNotNull(accountId),
                )
                intents += NavigationIntent.NavigateToRoute(route)
            }
            navigate(NavigationIntent.Composite(intents))
        },
    )
}

private fun premiumFlow(
    ownership: Flow<SendAddState.Ownership>,
    getProfiles: GetProfiles,
) = ownership.flatMapLatest { owner ->
    val id = owner.data.accountId ?: return@flatMapLatest flowOf(false)
    getProfiles().map { profiles -> profiles.firstOrNull(AccountId(id))?.premium == true }
}

private suspend fun RememberStateFlowScope.sendActions(form: SendForm): Flow<List<EditorAction>> {
    val title = translate(Res.string.sends_action_disable_title)
    val text = translate(Res.string.sends_action_disable_text)
    return form.disabled.map { disabled ->
        val toggle = EditorAction(
            id = "deactivate",
            title = title,
            text = text,
            selected = disabled,
            onToggle = form.disabled::value::set,
            onClick = { form.disabled.value = !form.disabled.value },
        )
        listOf(toggle)
    }
}
