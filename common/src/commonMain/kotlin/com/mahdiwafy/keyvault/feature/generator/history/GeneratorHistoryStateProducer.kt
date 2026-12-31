package com.mahdiwafy.keyvault.feature.generator.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.DGeneratorHistory
import com.mahdiwafy.keyvault.common.model.GetPasswordResult
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getShapeState
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetGeneratorHistory
import com.mahdiwafy.keyvault.common.usecase.GpgKeyExport
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPrivateExport
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPublicExport
import com.mahdiwafy.keyvault.common.usecase.KeyPairExport
import com.mahdiwafy.keyvault.common.usecase.KeyPrivateExport
import com.mahdiwafy.keyvault.common.usecase.KeyPublicExport
import com.mahdiwafy.keyvault.common.usecase.RemoveGeneratorHistory
import com.mahdiwafy.keyvault.common.usecase.RemoveGeneratorHistoryById
import com.mahdiwafy.keyvault.feature.auth.common.util.REGEX_EMAIL
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.createConfirmationDialogIntent
import com.mahdiwafy.keyvault.feature.decorator.ItemDecoratorDate
import com.mahdiwafy.keyvault.feature.decorator.forEachWithDecorUniqueSectionsOnly
import com.mahdiwafy.keyvault.feature.generator.gpgkey.GpgKeyActions
import com.mahdiwafy.keyvault.feature.generator.sshkey.SshKeyActions
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsState
import com.mahdiwafy.keyvault.feature.largetype.LargeTypeRoute
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.passwordleak.PasswordLeakRoute
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.selection.SelectionContent
import com.mahdiwafy.keyvault.ui.selection.SelectionItem
import com.mahdiwafy.keyvault.ui.selection.selectableState
import com.mahdiwafy.keyvault.ui.selection.selectionFlow
import com.mahdiwafy.keyvault.ui.selection.selectionHandle
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

@Composable
fun produceGeneratorHistoryState() = with(currentKoinScope()) {
    val getGeneratorHistory = getOrNull<GetGeneratorHistory>()
    if (getGeneratorHistory == null) {
        val stubState = GeneratorHistoryState(
            selection = null,
            options = persistentListOf(),
            items = persistentListOf(),
        )
        return@with Loadable.Ok(stubState)
    }

    produceGeneratorHistoryState(
        getGeneratorHistory = getGeneratorHistory,
        removeGeneratorHistory = get(),
        removeGeneratorHistoryById = get(),
        keyPairExport = get(),
        publicKeyExport = get(),
        privateKeyExport = get(),
        gpgKeyExport = get(),
        gpgPublicKeyExport = get(),
        gpgPrivateKeyExport = get(),
        dateFormatter = get(),
        clipboardService = get(),
        confirmationRouteFactory = get(),
    )
}

@Composable
fun produceGeneratorHistoryState(
    getGeneratorHistory: GetGeneratorHistory,
    removeGeneratorHistory: RemoveGeneratorHistory,
    removeGeneratorHistoryById: RemoveGeneratorHistoryById,
    keyPairExport: KeyPairExport,
    publicKeyExport: KeyPublicExport,
    privateKeyExport: KeyPrivateExport,
    gpgKeyExport: GpgKeyExport,
    gpgPublicKeyExport: GpgKeyPublicExport,
    gpgPrivateKeyExport: GpgKeyPrivateExport,
    dateFormatter: DateFormatter,
    clipboardService: ClipboardService,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Loadable<GeneratorHistoryState> = produceScreenState(
    initial = Loadable.Loading,
    key = "generator_history",
    args = arrayOf(
        getGeneratorHistory,
        removeGeneratorHistory,
        removeGeneratorHistoryById,
        dateFormatter,
        clipboardService,
    ),
) {
    generatorHistoryStateProducer(
        getGeneratorHistory = getGeneratorHistory,
        removeGeneratorHistory = removeGeneratorHistory,
        removeGeneratorHistoryById = removeGeneratorHistoryById,
        keyPairExport = keyPairExport,
        publicKeyExport = publicKeyExport,
        privateKeyExport = privateKeyExport,
        gpgKeyExport = gpgKeyExport,
        gpgPublicKeyExport = gpgPublicKeyExport,
        gpgPrivateKeyExport = gpgPrivateKeyExport,
        dateFormatter = dateFormatter,
        clipboardService = clipboardService,
        confirmationRouteFactory = confirmationRouteFactory,
    )
}

suspend fun RememberStateFlowScope.generatorHistoryStateProducer(
    getGeneratorHistory: GetGeneratorHistory,
    removeGeneratorHistory: RemoveGeneratorHistory,
    removeGeneratorHistoryById: RemoveGeneratorHistoryById,
    keyPairExport: KeyPairExport,
    publicKeyExport: KeyPublicExport,
    privateKeyExport: KeyPrivateExport,
    gpgKeyExport: GpgKeyExport,
    gpgPublicKeyExport: GpgKeyPublicExport,
    gpgPrivateKeyExport: GpgKeyPrivateExport,
    dateFormatter: DateFormatter,
    clipboardService: ClipboardService,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Flow<Loadable<GeneratorHistoryState>> {
    val selectionHandle = selectionHandle("selection")
    val copyFactory = copier()

    val itemsRawFlow = getGeneratorHistory()
        .shareInScreenScope()

    suspend fun onDeleteByItems(
        items: List<DGeneratorHistory>,
    ) {
        val title = if (items.size > 1) {
            translate(Res.string.generatorhistory_delete_many_confirmation_title)
        } else {
            translate(Res.string.generatorhistory_delete_one_confirmation_title)
        }
        val message = items
            .joinToString(separator = "\n") { it.value.message() }
        val intent = createConfirmationDialogIntent(
            confirmationRouteFactory = confirmationRouteFactory,
            icon = icon(Icons.Outlined.Delete),
            title = title,
            message = message,
        ) {
            val ids = items
                .mapNotNull { it.id }
                .toSet()
            removeGeneratorHistoryById(ids)
                .launchIn(appScope)
        }
        navigate(intent)
    }

    suspend fun onDeleteAll() {
        val intent = createConfirmationDialogIntent(
            confirmationRouteFactory = confirmationRouteFactory,
            icon = icon(Icons.Outlined.Delete),
            title = translate(Res.string.generatorhistory_clear_history_confirmation_title),
            message = translate(Res.string.generatorhistory_clear_history_confirmation_text),
        ) {
            removeGeneratorHistory()
                .launchIn(appScope)
        }
        navigate(intent)
    }

    val selectionFlow = selectionHandle.selectionFlow(
        scope = screenScope,
        itemsFlow = itemsRawFlow,
        getId = { it.id },
    ) { selectedItems ->
        val actions = buildContextItems {
            section {
                this += FlatItemAction(
                    id = "passwordHistory.generator.selection.remove",
                    leading = icon(Icons.Outlined.Delete),
                    title = Res.string.remove_from_history.wrap(),
                    danger = true,
                    onClick = onClick {
                        onDeleteByItems(selectedItems)
                    },
                )
            }
        }
        SelectionContent(
            actions = actions,
            items = {
                selectedItems
                    .map {
                        SelectionItem(
                            key = it.id.orEmpty(),
                            title = it.value.message(),
                            text = dateFormatter.formatDateTime(it.createdDate),
                        )
                    }
                    .toPersistentList()
            },
        )
    }

    val itemsValueFlow = itemsRawFlow
        .map { items ->
            items.map { item ->
                val type = when {
                    item.isPassword && item.isUsername -> null
                    item.isPassword -> GeneratorHistoryItem.Value.Type.PASSWORD
                    item.isUsername && item.value is GetPasswordResult.Value -> kotlin.run {
                        val isEmail = REGEX_EMAIL.matches(item.value.value)
                        if (isEmail) {
                            if (item.isEmailRelay) {
                                GeneratorHistoryItem.Value.Type.EMAIL_RELAY
                            } else {
                                GeneratorHistoryItem.Value.Type.EMAIL
                            }
                        } else {
                            GeneratorHistoryItem.Value.Type.USERNAME
                        }
                    }

                    item.isSshKey -> GeneratorHistoryItem.Value.Type.SSH_KEY
                    item.isGpgKey -> GeneratorHistoryItem.Value.Type.GPG_KEY

                    else -> null
                }
                val actions = buildContextItems {
                    when (val v = item.value) {
                        is GetPasswordResult.Value -> {
                            val content = v.value
                            section {
                                val (copyTitle, copyType) = when (type) {
                                    GeneratorHistoryItem.Value.Type.PASSWORD ->
                                        translate(Res.string.copy_password) to CopyText.Type.PASSWORD

                                    GeneratorHistoryItem.Value.Type.EMAIL,
                                    GeneratorHistoryItem.Value.Type.EMAIL_RELAY,
                                        ->
                                        translate(Res.string.copy_email) to CopyText.Type.EMAIL

                                    GeneratorHistoryItem.Value.Type.USERNAME ->
                                        translate(Res.string.copy_username) to CopyText.Type.USERNAME

                                    GeneratorHistoryItem.Value.Type.SSH_KEY ->
                                        translate(Res.string.copy_value) to CopyText.Type.VALUE

                                    GeneratorHistoryItem.Value.Type.GPG_KEY ->
                                        translate(Res.string.copy_fingerprint) to CopyText.Type.FINGERPRINT

                                    null -> translate(Res.string.copy_value) to CopyText.Type.VALUE
                                }
                                this += copyFactory.FlatItemAction(
                                    id = "passwordHistory.generator.item.${item.id}.copy",
                                    title = TextHolder.Value(copyTitle),
                                    value = content,
                                    hidden = item.isPassword,
                                    type = copyType,
                                )
                            }
                            section {
                                this += LargeTypeRoute.showInLargeTypeActionOrNull(
                                    translator = this@generatorHistoryStateProducer,
                                    text = content,
                                    colorize = item.isPassword,
                                    navigate = ::navigate,
                                )
                                this += LargeTypeRoute.showInLargeTypeActionAndLockOrNull(
                                    translator = this@generatorHistoryStateProducer,
                                    text = content,
                                    colorize = item.isPassword,
                                    navigate = ::navigate,
                                )
                            }
                            section {
                                // If the value type is a password, then offer to
                                // check it in the breaches.
                                if (type == GeneratorHistoryItem.Value.Type.PASSWORD) {
                                    this += PasswordLeakRoute.checkBreachesPasswordAction(
                                        translator = this@generatorHistoryStateProducer,
                                        password = content,
                                        navigate = ::navigate,
                                    )
                                }
                            }
                        }

                        is GetPasswordResult.AsyncKey -> {
                            val keyPair = v.keyPair
                            SshKeyActions.addAll(
                                keyPair = keyPair,
                                keyPairExport = keyPairExport,
                                publicKeyExport = publicKeyExport,
                                privateKeyExport = privateKeyExport,
                                copyItemFactory = copyFactory,
                            )
                        }

                        is GetPasswordResult.AsyncGpgKey -> {
                            val gpgKey = v.gpgKey
                            GpgKeyActions.addAll(
                                gpgKey = gpgKey,
                                gpgKeyExport = gpgKeyExport,
                                publicKeyExport = gpgPublicKeyExport,
                                privateKeyExport = gpgPrivateKeyExport,
                                copyItemFactory = copyFactory,
                            )
                        }
                    }
                    section {
                        val items = listOfNotNull(
                            item,
                        )
                        this += FlatItemAction(
                            id = "passwordHistory.generator.item.${item.id}.remove",
                            leading = icon(Icons.Outlined.Delete),
                            title = Res.string.remove_from_history.wrap(),
                            danger = true,
                            onClick = onClick {
                                onDeleteByItems(items)
                            },
                        )
                    }
                }
                GeneratorHistoryItem.Value(
                    id = item.id.orEmpty(),
                    title = item.value.message(),
                    text = dateFormatter.formatDateTime(item.createdDate),
                    type = type,
                    createdDate = item.createdDate,
                    dropdown = actions,
                    selectableState = selectionHandle.selectableState(item.id),
                )
            }
        }
    val itemsFlow = itemsValueFlow
        .map { items ->
            val decorator = ItemDecoratorDate<GeneratorHistoryItem, GeneratorHistoryItem.Value>(
                dateFormatter = dateFormatter,
                selector = { it.createdDate },
                factory = { id, text ->
                    GeneratorHistoryItem.Section(
                        id = id,
                        text = text,
                    )
                },
            )
            val out = mutableListOf<GeneratorHistoryItem>()
            items.forEachWithDecorUniqueSectionsOnly(
                decorator = decorator,
                tag = "GeneratorHistory",
                provideItemId = GeneratorHistoryItem::id,
            ) { item ->
                out += item
            }

            val itemsReShaped = out
                .mapListShape()
                .toPersistentList()
            itemsReShaped
        }
    val optionsFlow = itemsRawFlow
        .map { items ->
            items.isEmpty()
        }
        .distinctUntilChanged()
        .map { isEmpty ->
            if (isEmpty) {
                persistentListOf()
            } else {
                val action = FlatItemAction(
                    id = "passwordHistory.generator.clearHistory",
                    leading = icon(Icons.Outlined.Delete),
                    title = Res.string.generatorhistory_clear_history_title.wrap(),
                    danger = true,
                    onClick = onClick {
                        onDeleteAll()
                    },
                )
                persistentListOf(action)
            }
        }
    return combine(
        optionsFlow,
        selectionFlow,
        itemsFlow,
    ) { options, selection, items ->
        val state = GeneratorHistoryState(
            options = options,
            selection = selection,
            items = items.toImmutableList(),
        )
        Loadable.Ok(state)
    }
}

fun <T, R> Flow<T>.mapLatestScoped(
    block: suspend CoroutineScope.(T) -> R,
) = this
    .flatMapLatest { value ->
        flow<R> {
            coroutineScope {
                val result = block(value)
                emit(result)
                awaitCancellation()
            }
        }
    }
