package com.mahdiwafy.keyvault.feature.generator.wordlist.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.EmptyView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationNodeVisualStack
import com.mahdiwafy.keyvault.feature.search.list.SearchListScaffold
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import org.jetbrains.compose.resources.stringResource

@Composable
fun WordlistViewScreen(
    args: WordlistViewRoute.Args,
) {
    val loadableState = produceWordlistViewState(args)
    WordlistViewScreen(
        loadableState = loadableState,
    )
}

@Composable
fun WordlistViewScreen(
    loadableState: Loadable<WordlistViewState>,
) {
    val state = loadableState.getOrNull()
    val wordlist = state?.wordlist?.collectAsState()?.value

    // TODO: I should somehow sync it with the toolbar instead
    //  of assuming the placement of the composable.
    val visualStack = LocalNavigationNodeVisualStack.current
    val backVisible = visualStack.size > 1
    val searchIcon = !backVisible // otherwise it's too much icons in my opinion

    SearchListScaffold(
        loadableState = loadableState,
        title = wordlist?.wordlist?.name,
        searchPlaceholder = stringResource(Res.string.wordlist_word_search_placeholder),
        errorText = "Failed to load wordlist!",
        itemKey = { it.key },
        toolbarActions = {
            OptionsButton(actions = wordlist?.actions.orEmpty())
        },
        searchIcon = searchIcon,
        floatingActionState = rememberUpdatedState(
            newValue = FabState(
                onClick = wordlist?.onAddWords,
                model = null,
            ),
        ),
        floatingActionButton = {
            DefaultFab(
                icon = {
                    IconBox(main = Icons.Outlined.Add)
                },
                text = {
                    Text(
                        text = stringResource(Res.string.add),
                    )
                },
            )
        },
        skeleton = {
            skeletonItems()
        },
        noItems = { searching ->
            NoItemsPlaceholder(
                searching = searching,
            )
        },
    ) { item ->
        val wordActions = state?.wordActions
        val dropdown = remember(item.word, wordActions) {
            wordActions?.invoke(item.word).orEmpty()
        }
        WordlistViewItem(
            modifier = Modifier.animateItem(),
            item = item,
            dropdown = dropdown,
        )
    }
}

@Composable
private fun NoItemsPlaceholder(
    searching: Boolean,
) {
    if (searching) {
        EmptySearchView()
    } else {
        EmptyView(
            text = {
                Text(
                    text = stringResource(Res.string.wordlist_words_empty_label),
                )
            },
        )
    }
}

@Composable
private fun WordlistViewItem(
    modifier: Modifier,
    item: WordlistViewState.Item,
    dropdown: List<ContextItem>,
) {
    FlatDropdownSimpleExpressive(
        modifier = modifier,
        shapeState = item.shapeState,
        title = {
            Text(item.name)
        },
        dropdown = dropdown,
    )
}
