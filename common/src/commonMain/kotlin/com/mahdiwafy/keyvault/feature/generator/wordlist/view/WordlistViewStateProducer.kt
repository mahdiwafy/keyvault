package com.mahdiwafy.keyvault.feature.generator.wordlist.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.usecase.EditWordlist
import com.mahdiwafy.keyvault.common.usecase.EditWordlistWords
import com.mahdiwafy.keyvault.common.usecase.GetWordlistPrimitive
import com.mahdiwafy.keyvault.common.usecase.GetWordlists
import com.mahdiwafy.keyvault.common.usecase.RemoveWordlistById
import com.mahdiwafy.keyvault.common.util.UniqueKeyBuilder
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsAttempt
import com.mahdiwafy.keyvault.feature.generator.wordlist.util.WordlistUtil
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.keyboard.searchQueryShortcuts
import com.mahdiwafy.keyvault.feature.search.search.indexed
import com.mahdiwafy.keyvault.feature.search.search.mapSearch
import com.mahdiwafy.keyvault.feature.search.search.mapShape
import com.mahdiwafy.keyvault.feature.search.search.searchFilter
import com.mahdiwafy.keyvault.feature.search.search.searchQueryHandle
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.autoclose.launchAutoPopSelfHandler
import com.mahdiwafy.keyvault.ui.buildContextItems
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.compose.currentKoinScope

private class WordlistViewUiException(
    msg: String,
    cause: Throwable,
) : RuntimeException(msg, cause)

@Composable
fun produceWordlistViewState(
    args: WordlistViewRoute.Args,
) = with(currentKoinScope()) {
    produceWordlistViewState(
        args = args,
        editWordlist = get(),
        editWordlistWords = get(),
        removeWordlistById = get(),
        getWordlists = get(),
        getWordlistPrimitive = get(),
        confirmationRouteFactory = get(),
    )
}

@Composable
fun produceWordlistViewState(
    args: WordlistViewRoute.Args,
    editWordlist: EditWordlist,
    editWordlistWords: EditWordlistWords,
    removeWordlistById: RemoveWordlistById,
    getWordlists: GetWordlists,
    getWordlistPrimitive: GetWordlistPrimitive,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Loadable<WordlistViewState> = produceScreenState(
    key = "wordlist_view",
    initial = Loadable.Loading,
    args = arrayOf(
        args,
    ),
) {
    wordlistViewStateProducer(
        args = args,
        editWordlist = editWordlist,
        editWordlistWords = editWordlistWords,
        removeWordlistById = removeWordlistById,
        getWordlists = getWordlists,
        getWordlistPrimitive = getWordlistPrimitive,
        confirmationRouteFactory = confirmationRouteFactory,
    )
}

suspend fun RememberStateFlowScope.wordlistViewStateProducer(
    args: WordlistViewRoute.Args,
    editWordlist: EditWordlist,
    editWordlistWords: EditWordlistWords,
    removeWordlistById: RemoveWordlistById,
    getWordlists: GetWordlists,
    getWordlistPrimitive: GetWordlistPrimitive,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Flow<Loadable<WordlistViewState>> {
    val queryHandle = searchQueryHandle("query")
    searchQueryShortcuts(queryHandle)
    val queryFlow = searchFilter(queryHandle)

    val wordlistFlow = getWordlists()
        .map { wordlists ->
            val wordlist = wordlists
                .firstOrNull { it.idRaw == args.wordlistId }
            if (wordlist != null) {
                val actions = buildContextItems {
                    section {
                        this += FlatItemAction(
                            id = "wordlist.edit",
                            icon = Icons.Outlined.Edit,
                            title = Res.string.edit.wrap(),
                            onClick = onClick {
                                WordlistUtil.onRename(
                                    confirmationRouteFactory = confirmationRouteFactory,
                                    editWordlist = editWordlist,
                                    entity = wordlist,
                                )
                            },
                        )
                    }
                    section {
                        val wordlistAsItems = listOf(wordlist)
                        this += FlatItemAction(
                            id = "wordlist.delete",
                            icon = Icons.Outlined.Delete,
                            title = Res.string.delete.wrap(),
                            danger = true,
                            onClick = onClick {
                                WordlistUtil.onDeleteByItems(
                                    confirmationRouteFactory = confirmationRouteFactory,
                                    removeWordlistById = removeWordlistById,
                                    items = wordlistAsItems,
                                )
                            },
                        )
                    }
                }
                WordlistViewState.Wordlist(
                    wordlist = wordlist,
                    actions = actions,
                    onAddWords = onClick {
                        WordlistUtil.onAddWords(
                            confirmationRouteFactory = confirmationRouteFactory,
                            editWordlistWords = editWordlistWords,
                            getWordlistPrimitive = getWordlistPrimitive,
                            wordlistId = args.wordlistId,
                        )
                    },
                )
            } else {
                null
            }
        }
        .stateIn(screenScope)
    launchAutoPopSelfHandler(wordlistFlow)

    fun buildWordActions(word: String) = buildContextItems {
        section {
            this += FlatItemAction(
                id = "wordlist.word.edit",
                icon = Icons.Outlined.Edit,
                title = Res.string.edit.wrap(),
                onClick = onClick {
                    WordlistUtil.onEditWord(
                        confirmationRouteFactory = confirmationRouteFactory,
                        editWordlistWords = editWordlistWords,
                        getWordlistPrimitive = getWordlistPrimitive,
                        wordlistId = args.wordlistId,
                        word = word,
                    )
                },
            )
        }
        section {
            this += FlatItemAction(
                id = "wordlist.word.delete",
                icon = Icons.Outlined.Delete,
                title = Res.string.delete.wrap(),
                danger = true,
                onClick = onClick {
                    WordlistUtil.onDeleteWord(
                        confirmationRouteFactory = confirmationRouteFactory,
                        editWordlistWords = editWordlistWords,
                        wordlistId = args.wordlistId,
                        word = word,
                    )
                },
            )
        }
    }

    // One instance, so that the rows keep their remembered actions.
    val wordActions: (String) -> ImmutableList<ContextItem> = ::buildWordActions

    fun List<String>.toItems(): List<WordlistViewState.Item> {
        val keyBuilder = UniqueKeyBuilder()
        return this
            .map { word ->
                WordlistViewState.Item(
                    key = keyBuilder.build(word),
                    word = word,
                    name = AnnotatedString(word),
                )
            }
    }

    val itemsFlow = getWordlistPrimitive(args.wordlistId)
        .map { words ->
            words
                .toItems()
                .indexed { it.name.text }
        }
        .mapSearch(
            handle = queryHandle,
        ) { item, result ->
            // Replace the origin text with the one with
            // search decor applied to it.
            item.copy(name = result.highlightedText)
        }
        .mapShape()
    val contentFlow = itemsFlow
        .crashlyticsAttempt { e ->
            val msg = "Failed to get the wordlist primitive list!"
            WordlistViewUiException(
                msg = msg,
                cause = e,
            )
        }
    return contentFlow
        .map { content ->
            val state = WordlistViewState(
                wordlist = wordlistFlow,
                filter = queryFlow,
                content = content,
                wordActions = wordActions,
            )
            Loadable.Ok(state)
        }
}
