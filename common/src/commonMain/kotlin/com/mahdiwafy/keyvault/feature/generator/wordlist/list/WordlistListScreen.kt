package com.mahdiwafy.keyvault.feature.generator.wordlist.list

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.URL_DOCS_GENERATOR_CUSTOM_WORDLISTS
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.flatMap
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.EmptyView
import com.mahdiwafy.keyvault.feature.ErrorView
import com.mahdiwafy.keyvault.feature.filepicker.ContentFileDropTarget
import com.mahdiwafy.keyvault.feature.generator.wordlist.view.WordlistViewRoute
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.rememberSecretAccentColor
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.navigationNextEntryOrNull
import com.mahdiwafy.keyvault.feature.twopane.LocalHasDetailPane
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.AvatarBuilder
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.DefaultSelection
import com.mahdiwafy.keyvault.ui.DropdownMenuItemFlat
import com.mahdiwafy.keyvault.ui.DropdownMinWidth
import com.mahdiwafy.keyvault.ui.DropdownScopeImpl
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.FlatItemLayout
import com.mahdiwafy.keyvault.ui.KeyVaultDropdownMenu
import com.mahdiwafy.keyvault.ui.RequestLazyListScrollOnRevision
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.theme.selectedContainer
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
fun WordlistListScreen(
) {
    val loadableState = produceWordlistListState(
    )
    WordlistListScreen(
        loadableState = loadableState,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun WordlistListScreen(
    loadableState: Loadable<WordlistListState>,
) {
    val scrollBehavior = ToolbarBehavior.behavior()

    val contentOrNull = loadableState.getOrNull()?.content?.getOrNull()?.getOrNull()
    val listRevision = contentOrNull?.revision
    val listState = remember {
        LazyListState(
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 0,
        )
    }

    RequestLazyListScrollOnRevision(
        listState = listState,
        revision = listRevision,
    )

    val primaryActionsDropdownVisibleState = remember {
        mutableStateOf(false)
    }
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(stringResource(Res.string.wordlist_list_header_title))
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
                actions = {
                    val navigationController by rememberUpdatedState(LocalNavigationController.current)
                    IconButton(
                        onClick = {
                            val intent = NavigationIntent.NavigateToBrowser(
                                url = URL_DOCS_GENERATOR_CUSTOM_WORDLISTS,
                            )
                            navigationController.queue(intent)
                        },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = null,
                        )
                    }
                },
            )
        },
        bottomBar = {
            val selectionOrNull = contentOrNull?.selection
            DefaultSelection(
                state = selectionOrNull,
            )
        },
        floatingActionState = run {
            val actions = contentOrNull?.primaryActions.orEmpty()
            val onClick = if (actions.isNotEmpty()) {
                // lambda
                {
                    primaryActionsDropdownVisibleState.value = true
                }
            } else {
                null
            }
            val state = FabState(
                onClick = onClick,
                model = null,
            )
            rememberUpdatedState(newValue = state)
        },
        floatingActionButton = {
            DefaultFab(
                icon = {
                    IconBox(main = Icons.Outlined.Add)

                    // Inject the dropdown popup to the bottom of the
                    // content.
                    val onDismissRequest = remember(primaryActionsDropdownVisibleState) {
                        // lambda
                        {
                            primaryActionsDropdownVisibleState.value = false
                        }
                    }
                    KeyVaultDropdownMenu(
                        expanded = primaryActionsDropdownVisibleState.value,
                        onDismissRequest = onDismissRequest,
                    ) {
                        val actions = contentOrNull?.primaryActions.orEmpty()
                        actions.forEachIndexed { index, action ->
                            DropdownMenuItemFlat(
                                action = action,
                            )
                        }
                    }
                },
                text = {
                    Text(
                        text = stringResource(Res.string.add),
                    )
                },
            )
        },
        overlay = {
            ContentFileDropTarget(
                text = stringResource(Res.string.wordlist_drop_file_here),
                onFileDrop = contentOrNull?.onFileDrop,
            )
        },
        listState = listState,
    ) {
        val contentState = loadableState
            .flatMap { it.content }
        when (contentState) {
            is Loadable.Loading -> {
                skeletonItems()
            }

            is Loadable.Ok -> {
                contentState.value.fold(
                    ifLeft = { e ->
                        item("error") {
                            ErrorView(
                                text = {
                                    Text(text = "Failed to load wordlist list!")
                                },
                                exception = e,
                            )
                        }
                    },
                    ifRight = { content ->
                        val items = content.items
                        if (items.isEmpty()) {
                            item("empty") {
                                NoItemsPlaceholder()
                            }
                        }

                        items(
                            items = items,
                            key = { it.key },
                        ) { item ->
                            WordlistItem(
                                modifier = Modifier
                                    .animateItem(),
                                item = item,
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun NoItemsPlaceholder(
    modifier: Modifier = Modifier,
) {
    EmptyView(
        modifier = modifier,
        text = {
            Text(
                text = stringResource(Res.string.wordlist_empty_label),
            )
        },
    )
}

@Composable
private fun WordlistItem(
    modifier: Modifier,
    item: WordlistListState.Item,
) {
    val selectableState by item.selectableState.collectAsState()

    val onClick = selectableState.onClick
    // fallback to default
        ?: item.onClick
            .takeIf { selectableState.can }
    val onLongClick = selectableState.onLongClick

    val backgroundColor = when {
        selectableState.selected -> MaterialTheme.colorScheme.primaryContainer
        else -> run {
            if (LocalHasDetailPane.current) {
                val nextEntry = navigationNextEntryOrNull()
                val nextRoute = nextEntry?.route as? WordlistViewRoute

                val selected = nextRoute?.args?.wordlistId == item.wordlistId
                if (selected) {
                    return@run MaterialTheme.colorScheme.selectedContainer
                }
            }

            Color.Unspecified
        }
    }
    FlatItemSimpleExpressive(
        modifier = modifier,
        backgroundColor = backgroundColor,
        shapeState = item.shapeState,
        leading = {
            val accent = rememberSecretAccentColor(
                accentLight = item.accentLight,
                accentDark = item.accentDark,
            )
            AvatarBuilder(
                icon = item.icon,
                accent = accent,
                active = true,
                badge = {
                    // Do nothing.
                },
            )
        },
        title = {
            Text(item.title)
        },
        text = {
            Column {
                Spacer(
                    modifier = Modifier
                        .height(4.dp),
                )
                val codeModifier = Modifier
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        modifier = Modifier
                            .width(14.dp),
                        imageVector = Icons.Outlined.Book,
                        contentDescription = null,
                        tint = LocalTextStyle.current.color,
                    )
                    Spacer(
                        modifier = Modifier
                            .width(8.dp),
                    )
                    Text(
                        modifier = codeModifier,
                        text = item.counter,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2,
                    )
                }
            }
        },
        trailing = {
            Spacer(
                modifier = Modifier
                    .width(8.dp),
            )

            val checkbox = when {
                selectableState.selecting -> true
                else -> false
            }
            Crossfade(
                modifier = Modifier
                    .size(
                        width = 36.dp,
                        height = 36.dp,
                    ),
                targetState = checkbox,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (it) {
                        Checkbox(
                            checked = selectableState.selected,
                            onCheckedChange = null,
                        )
                    } else {
                        ChevronIcon()
                    }
                }
            }
        },
        onClick = onClick,
        onLongClick = onLongClick,
    )
}
