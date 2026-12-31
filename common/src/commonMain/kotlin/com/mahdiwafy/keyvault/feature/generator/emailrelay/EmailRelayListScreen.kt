package com.mahdiwafy.keyvault.feature.generator.emailrelay

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.flatMap
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.EmptyView
import com.mahdiwafy.keyvault.feature.ErrorView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.rememberSecretAccentColor
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.AvatarBuilder
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.DefaultSelection
import com.mahdiwafy.keyvault.ui.DropdownMenuItemFlat
import com.mahdiwafy.keyvault.ui.DropdownMinWidth
import com.mahdiwafy.keyvault.ui.DropdownScopeImpl
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmptyForRow
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.KeyVaultDropdownMenu
import com.mahdiwafy.keyvault.ui.RequestLazyListScrollOnRevision
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import com.mahdiwafy.keyvault.ui.util.DividerColor
import org.jetbrains.compose.resources.stringResource

@Composable
fun EmailRelayListScreen(
) {
    val loadableState = produceEmailRelayListState(
    )
    EmailRelayListScreen(
        loadableState = loadableState,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun EmailRelayListScreen(
    loadableState: Loadable<EmailRelayListState>,
) {
    val scrollBehavior = ToolbarBehavior.behavior()

    val listRevision =
        loadableState.getOrNull()?.content?.getOrNull()?.getOrNull()?.revision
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

    val dp = remember {
        mutableStateOf(false)
    }
    val rp = remember {
        mutableStateOf(false)
    }
    val pitems = loadableState.getOrNull()?.content?.getOrNull()?.getOrNull()?.primaryActions
    if (pitems.isNullOrEmpty()) {
        dp.value = false
    }

    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(stringResource(Res.string.emailrelay_list_header_title))
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            val selectionOrNull =
                loadableState.getOrNull()?.content?.getOrNull()?.getOrNull()?.selection
            DefaultSelection(
                state = selectionOrNull,
            )
        },
        floatingActionState = run {
            val fabVisible = !pitems.isNullOrEmpty()
            val fabState = if (fabVisible) {
                FabState(
                    onClick = {
                        dp.value = true
                    },
                    model = null,
                )
            } else {
                null
            }
            rememberUpdatedState(newValue = fabState)
        },
        floatingActionButton = {
            DefaultFab(
                icon = {
                    IconBox(main = Icons.Outlined.Add)

                    // Inject the dropdown popup to the bottom of the
                    // content.
                    val onDismissRequest = remember(dp) {
                        // lambda
                        {
                            dp.value = false
                        }
                    }
                    KeyVaultDropdownMenu(
                        expanded = dp.value,
                        onDismissRequest = onDismissRequest,
                    ) {
                        pitems?.forEachIndexed { index, action ->
                            DropdownMenuItemFlat(
                                action = action,
                            )
                        }
                    }
                },
                text = {
                    Text(
                        text = stringResource(Res.string.add_integration),
                    )
                },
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
                                    Text(text = "Failed to load app list!")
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
                            EmailRelayItem(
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
                text = stringResource(Res.string.emailrelay_empty_label),
            )
        },
    )
}

@Composable
private fun EmailRelayItem(
    modifier: Modifier,
    item: EmailRelayListState.Item,
) {
    val selectableState by item.selectableState.collectAsState()
    val backgroundColor = when {
        selectableState.selected -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Unspecified
    }
    FlatDropdownSimpleExpressive(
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
        trailing = {
            Text(
                modifier = Modifier
                    .widthIn(max = 128.dp)
                    .padding(
                        top = 8.dp,
                        bottom = 8.dp,
                    )
                    .border(
                        Dp.Hairline,
                        DividerColor,
                        MaterialTheme.shapes.small,
                    )
                    .padding(
                        horizontal = 8.dp,
                        vertical = 4.dp,
                    ),
                text = item.service,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.End,
                maxLines = 2,
            )
            ExpandedIfNotEmptyForRow(
                selectableState.selected.takeIf { selectableState.selecting },
            ) { selected ->
                Checkbox(
                    modifier = Modifier
                        .padding(start = 16.dp),
                    checked = selected,
                    onCheckedChange = null,
                )
            }
        },
        dropdown = item.dropdown,
        onClick = selectableState.onClick,
        onLongClick = selectableState.onLongClick,
        enabled = true,
    )
}
