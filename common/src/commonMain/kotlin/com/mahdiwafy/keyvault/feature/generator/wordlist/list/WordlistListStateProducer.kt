package com.mahdiwafy.keyvault.feature.generator.wordlist.list

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.runtime.Composable
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.model.DGeneratorWordlist
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getShapeState
import com.mahdiwafy.keyvault.common.usecase.AddWordlist
import com.mahdiwafy.keyvault.common.usecase.EditWordlist
import com.mahdiwafy.keyvault.common.usecase.GetWordlists
import com.mahdiwafy.keyvault.common.usecase.NumberFormatter
import com.mahdiwafy.keyvault.common.usecase.RemoveWordlistById
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.toConfirmationFile
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsAttempt
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.feature.generator.emailrelay.EmailRelayListState
import com.mahdiwafy.keyvault.feature.generator.wordlist.WordlistsRoute
import com.mahdiwafy.keyvault.feature.generator.wordlist.util.WordlistUtil
import com.mahdiwafy.keyvault.feature.generator.wordlist.view.WordlistViewRoute
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemIcon
import com.mahdiwafy.keyvault.feature.home.vault.model.short
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigateToDetail
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.KeyVaultWebsite
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.selection.SelectionContent
import com.mahdiwafy.keyvault.ui.selection.SelectionItem
import com.mahdiwafy.keyvault.ui.selection.selectableState
import com.mahdiwafy.keyvault.ui.selection.selectionFlow
import com.mahdiwafy.keyvault.ui.selection.selectionHandle
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope
import com.mahdiwafy.keyvault.ui.theme.toColor

private class WordlistListUiException(
    msg: String,
    cause: Throwable,
) : RuntimeException(msg, cause)

@Composable
fun produceWordlistListState(
) = with(currentKoinScope()) {
    produceWordlistListState(
        addWordlist = get(),
        editWordlist = get(),
        removeWordlistById = get(),
        getWordlists = get(),
        numberFormatter = get(),
        confirmationRouteFactory = get(),
    )
}

@Composable
fun produceWordlistListState(
    addWordlist: AddWordlist,
    editWordlist: EditWordlist,
    removeWordlistById: RemoveWordlistById,
    getWordlists: GetWordlists,
    numberFormatter: NumberFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Loadable<WordlistListState> = produceScreenState(
    key = "wordlist_list",
    initial = Loadable.Loading,
    args = arrayOf(),
) {
    wordlistListStateProducer(
        addWordlist = addWordlist,
        editWordlist = editWordlist,
        removeWordlistById = removeWordlistById,
        getWordlists = getWordlists,
        numberFormatter = numberFormatter,
        confirmationRouteFactory = confirmationRouteFactory,
    )
}

suspend fun RememberStateFlowScope.wordlistListStateProducer(
    addWordlist: AddWordlist,
    editWordlist: EditWordlist,
    removeWordlistById: RemoveWordlistById,
    getWordlists: GetWordlists,
    numberFormatter: NumberFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Flow<Loadable<WordlistListState>> {
    val selectionHandle = selectionHandle("selection")

    fun onView(entity: DGeneratorWordlist) {
        val route = WordlistViewRoute(
            args = WordlistViewRoute.Args(
                wordlistId = entity.idRaw,
            ),
        )
        navigateToDetail(
            routerId = WordlistsRoute.ROUTER_NAME,
            route = route,
        )
    }

    fun onFileDrop(file: FilePickerResult) = action {
        WordlistUtil.onNewFromFile(
            confirmationRouteFactory = confirmationRouteFactory,
            addWordlist = addWordlist,
            initialFile = file.toConfirmationFile(),
        )
    }

    val itemsRawFlow = getWordlists()
    val selectionFlow = selectionHandle.selectionFlow(
        scope = screenScope,
        itemsFlow = itemsRawFlow,
        getId = { it.id },
    ) { selectedItems ->
        val actions = buildContextItems {
            if (selectedItems.size == 1) {
                section {
                    val selectedItem = selectedItems.first()
                    this += FlatItemAction(
                        id = "wordlist.selection.edit",
                        icon = Icons.Outlined.Edit,
                        title = Res.string.edit.wrap(),
                        onClick = onClick {
                            WordlistUtil.onRename(
                                confirmationRouteFactory = confirmationRouteFactory,
                                editWordlist = editWordlist,
                                entity = selectedItem,
                            )
                        },
                    )
                }
            }
            section {
                this += FlatItemAction(
                    id = "wordlist.selection.delete",
                    leading = icon(Icons.Outlined.Delete),
                    title = Res.string.delete.wrap(),
                    danger = true,
                    onClick = onClick {
                        WordlistUtil.onDeleteByItems(
                            confirmationRouteFactory = confirmationRouteFactory,
                            removeWordlistById = removeWordlistById,
                            items = selectedItems,
                        )
                    },
                )
            }
        }
        val selectionItems = selectedItems
            .map {
                val quantity = it.wordCount.toInt()
                val counter = translate(
                    Res.plurals.word_count_plural,
                    quantity,
                    numberFormatter.formatNumber(quantity),
                )
                SelectionItem(
                    key = it.id,
                    title = it.name,
                    text = counter,
                    icon = VaultItemIcon.TextIcon.short(it.name),
                    accent = it.accentColor,
                )
            }
            .toPersistentList()
        SelectionContent(
            actions = actions,
            // Word counts need a suspending translation,
            // and a user has a handful of wordlists.
            items = { selectionItems },
        )
    }
    val itemsFlow = itemsRawFlow
        .map { list ->
            val items = list
                .map {
                    val icon = VaultItemIcon.TextIcon.short(it.name)

                    val quantity = it.wordCount.toInt()
                    val counter = translate(
                        Res.plurals.word_count_plural,
                        quantity,
                        numberFormatter.formatNumber(quantity),
                    )
                    WordlistListState.Item(
                        key = it.id,
                        title = it.name,
                        counter = counter,
                        icon = icon,
                        wordlistId = it.idRaw,
                        accentLight = it.accentColor.light.toColor(),
                        accentDark = it.accentColor.dark.toColor(),
                        selectableState = selectionHandle.selectableState(it.id),
                        onClick = ::onView
                            .partially1(it),
                    )
                }
                .toList()
            val itemsReShaped = items
                .mapListShape()
                .toImmutableList()
            itemsReShaped
        }
        .crashlyticsAttempt { e ->
            val msg = "Failed to get the wordlist list!"
            WordlistListUiException(
                msg = msg,
                cause = e,
            )
        }
    val primaryActions = buildContextItems {
        section {
            this += FlatItemAction(
                id = "wordlist.addFromFile",
                leading = icon(Icons.Outlined.AttachFile),
                title = Res.string.wordlist_add_wordlist_via_file_title.wrap(),
                onClick = onClick {
                    WordlistUtil.onNewFromFile(
                        confirmationRouteFactory = confirmationRouteFactory,
                        addWordlist = addWordlist,
                    )
                },
                )
                this += FlatItemAction(
                    id = "wordlist.addFromUrl",
                    leading = icon(Icons.Outlined.KeyVaultWebsite),
                    title = Res.string.wordlist_add_wordlist_via_url_title.wrap(),
                    onClick = onClick {
                        WordlistUtil.onNewFromUrl(
                            confirmationRouteFactory = confirmationRouteFactory,
                            addWordlist = addWordlist,
                        )
                    },
                )
        }
    }
    val contentFlow = combine(
        selectionFlow,
        itemsFlow,
    ) { selection, itemsResult ->
        val contentOrException = itemsResult
            .map { items ->
                WordlistListState.Content(
                    revision = 0,
                    items = items,
                    selection = selection,
                    primaryActions = primaryActions,
                    // Like the Send list, a drop does nothing
                    // while you select items.
                    onFileDrop = ::onFileDrop
                        .takeIf { selection == null },
                )
            }
        Loadable.Ok(contentOrException)
    }
    return contentFlow
        .map { content ->
            val state = WordlistListState(
                content = content,
            )
            Loadable.Ok(state)
        }
}
