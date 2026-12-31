package com.mahdiwafy.keyvault.feature.send.list

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoDelete
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.pullrefresh.PullRefreshState
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalAbsoluteTonalElevation
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.LocalAppMode
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.expired
import com.mahdiwafy.keyvault.common.model.expiredFlow
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.EmptyView
import com.mahdiwafy.keyvault.feature.filepicker.ContentFileDropTarget
import com.mahdiwafy.keyvault.feature.home.vault.component.AddAccountView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemLayoutExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.home.vault.component.itemGroup
import com.mahdiwafy.keyvault.feature.home.vault.component.rememberSecretAccentColor
import com.mahdiwafy.keyvault.feature.home.vault.component.surfaceColorAtElevationSemi
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationEntry
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationRouter
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.search.filter.FilterButton
import com.mahdiwafy.keyvault.feature.search.filter.FilterScreen
import com.mahdiwafy.keyvault.feature.search.sort.SortButton
import com.mahdiwafy.keyvault.feature.send.SendItem
import com.mahdiwafy.keyvault.feature.send.SendListState
import com.mahdiwafy.keyvault.feature.send.SendRoute
import com.mahdiwafy.keyvault.feature.send.sendListScreenState
import com.mahdiwafy.keyvault.feature.send.view.SendViewRoute
import com.mahdiwafy.keyvault.feature.send.view.SendViewRouteFactory
import com.mahdiwafy.keyvault.feature.twopane.LocalHasDetailPane
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneScreen
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.AvatarBadgeIcon
import com.mahdiwafy.keyvault.ui.AvatarBuilder
import com.mahdiwafy.keyvault.ui.CollectedEffect
import com.mahdiwafy.keyvault.ui.Compose
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.DefaultSelection
import com.mahdiwafy.keyvault.ui.DisabledEmphasisAlpha
import com.mahdiwafy.keyvault.ui.DropdownMenuItemFlat
import com.mahdiwafy.keyvault.ui.DropdownMinWidth
import com.mahdiwafy.keyvault.ui.DropdownScopeImpl
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.KeyVaultDropdownMenu
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.focus.FocusRequester2
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.icons.KeyVaultNote
import com.mahdiwafy.keyvault.ui.icons.KeyVaultView
import com.mahdiwafy.keyvault.ui.pulltosearch.PullToSearch
import com.mahdiwafy.keyvault.ui.pulltosearch.pullToSearch
import com.mahdiwafy.keyvault.ui.scrollbar.rememberScrollbarSections
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItemAvatar
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonSection
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.selectedContainer
import com.mahdiwafy.keyvault.ui.toolbar.CustomToolbar
import com.mahdiwafy.keyvault.ui.toolbar.content.CustomSearchbarContent
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.currentKoinScope

@Composable
fun SendListScreen(
    args: SendRoute.Args,
) {
    val sendViewRouteFactory = currentKoinScope().get<SendViewRouteFactory>()
    val state = sendListScreenState(
        args = args,
        highlightBackgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
        highlightContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        mode = LocalAppMode.current,
    )
    val old = remember {
        mutableStateOf<SendListState?>(null)
    }
    SideEffect {
        old.value = state
    }

    val wtf = (state.content as? SendListState.Content.Items)?.onSelected
    Compose {
        val screenId = LocalNavigationEntry.current.id
        val screenStack = LocalNavigationRouter.current.value
        val childBackStackFlow = remember(
            screenId,
            screenStack,
        ) {
            snapshotFlow {
                val backStack = screenStack
                    .indexOfFirst { it.id == screenId }
                    // take the next screen
                    .inc()
                    // check if in range
                    .takeIf { it in 1 until screenStack.size }
                    ?.let { index ->
                        screenStack.subList(
                            fromIndex = index,
                            toIndex = screenStack.size,
                        )
                    }
                    .orEmpty()
                backStack
            }
        }
        LaunchedEffect(wtf, childBackStackFlow) {
            childBackStackFlow.collect { backStack ->
                val firstRoute = backStack.firstOrNull()?.route as? SendViewRoute?
                wtf?.invoke(firstRoute?.sendId)
            }
        }
    }

    val xd by rememberUpdatedState(LocalNavigationEntry.current.id)
    val controller by rememberUpdatedState(LocalNavigationController.current)
    CollectedEffect(state.sideEffects.showBiometricPromptFlow) {
        val route = sendViewRouteFactory.create(
            sendId = it.id,
            accountId = it.accountId,
        )
        val intent = NavigationIntent.Composite(
            listOf(
                NavigationIntent.PopById(xd),
                NavigationIntent.NavigateToRoute(route),
            ),
        )
        controller.queue(intent)
    }

    val focusRequester = remember {
        FocusRequester2()
    }
    val pullRefreshState = rememberPullRefreshState(
        refreshing = false,
        onRefresh = {
            focusRequester.requestFocus()
        },
    )
    val scrollBehavior = ToolbarBehavior.behavior()
    TwoPaneScreen(
        header = { modifier ->
            val subtitle = textResource(args.appBar?.subtitle)
            CustomSearchbarContent(
                modifier = modifier,
                searchFieldModifier = Modifier,
                searchFieldModel = state.query,
                searchFieldPlaceholder = stringResource(Res.string.send_main_search_placeholder),
                focusRequester = focusRequester,
                title = args.appBar?.title
                    ?: stringResource(Res.string.send_main_header_title),
                subtitle = subtitle,
                icon = {
                    NavigationIcon()
                },
                actions = {
                    SendListSortButton(
                        state = state,
                    )
                    OptionsButton(
                        actions = state.actions,
                    )
                },
            )
        },
        detail = { modifier ->
            SendListFilterScreen(
                modifier = modifier,
                state = state,
            )
        },
    ) { modifier, tabletUi ->
        val subtitle = textResource(args.appBar?.subtitle)
        SendScreenContent(
            modifier = modifier,
            state = state,
            tabletUi = tabletUi,
            focusRequester = focusRequester,
            title = args.appBar?.title,
            subtitle = subtitle,
            pullRefreshState = pullRefreshState,
            scrollBehavior = scrollBehavior,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SendScreenContent(
    modifier: Modifier = Modifier,
    state: SendListState,
    tabletUi: Boolean,
    focusRequester: FocusRequester2,
    title: String?,
    subtitle: String?,
    pullRefreshState: PullRefreshState,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val dp = remember {
        mutableStateOf(false)
    }
    if (state.primaryActions.isEmpty()) {
        dp.value = false
    }
    val items = (state.content as? SendListState.Content.Items)?.list
    val scrollbarSections = rememberScrollbarSections(items) { item ->
        (item as? SendItem.Section)?.text?.let(TextHolder::Value)
    }
    ScaffoldLazyColumn(
        modifier = modifier
            .pullToSearch(pullRefreshState)
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            if (tabletUi) {
                return@ScaffoldLazyColumn
            }

            CustomToolbar(
                scrollBehavior = scrollBehavior,
            ) {
                CustomSearchbarContent(
                    modifier = Modifier,
                    searchFieldModifier = Modifier,
                    searchFieldModel = state.query,
                    searchFieldPlaceholder = stringResource(Res.string.send_main_search_placeholder),
                    focusRequester = focusRequester,
                    title = title
                        ?: stringResource(Res.string.send_main_header_title),
                    subtitle = subtitle,
                    icon = {
                        NavigationIcon()
                    },
                    actions = {
                        SendListFilterButton(
                            state = state,
                        )
                        SendListSortButton(
                            state = state,
                        )
                        OptionsButton(
                            actions = state.actions,
                        )
                    },
                )
            }
        },
        floatingActionState = run {
            val fabVisible = state.primaryActions.isNotEmpty()
            val fabState = if (fabVisible) {
                // If there's only one primary action, then there's no
                // need to show the dropdown.
                val onClick = run {
                    val action =
                        state.primaryActions.firstNotNullOfOrNull { it as? FlatItemAction }
                    action?.onClick
                        ?.takeIf {
                            val count = state.primaryActions
                                .count { it is FlatItemAction }
                            count == 1
                        }
                } ?:
                // lambda
                {
                    dp.value = true
                }
                FabState(
                    onClick = onClick,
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
                        state.primaryActions.forEachIndexed { index, action ->
                            DropdownMenuItemFlat(
                                action = action,
                            )
                        }
                    }
                },
                text = {
                    Text(
                        text = stringResource(Res.string.send_main_new_item_button),
                    )
                },
            )
        },
        pullRefreshState = pullRefreshState,
        bottomBar = {
            val selectionOrNull = (state.content as? SendListState.Content.Items)?.selection
            DefaultSelection(
                state = selectionOrNull,
            )
        },
        overlay = {
            PullToSearch(
                modifier = Modifier
                    .padding(contentPadding.value),
                pullRefreshState = pullRefreshState,
            )

            ContentFileDropTarget(
                text = stringResource(Res.string.send_main_drop_file_to_create),
                onFileDrop = state.onFileDrop,
            )
        },
        scrollbarSections = scrollbarSections,
    ) {
        when (state.content) {
            is SendListState.Content.Skeleton -> {
                item("skeleton.header") {
                    SkeletonSection()
                }
                // Show a bunch of skeleton items, so it makes an impression of a
                // fully loaded screen.
                skeletonItems(
                    avatar = SkeletonItemAvatar.LARGE,
                )
            }

            else -> {
                if (state.content is SendListState.Content.AddAccount) {
                    item("header.add_account") {
                        AddAccountView(
                            onClick = state.content.onAddAccount,
                        )
                    }
                }
                val list = (state.content as? SendListState.Content.Items)?.list.orEmpty()
                itemGroup(
                    items = list,
                    key = { it.id },
                    isRow = { it is SendItem.Item },
                ) { model ->
                    VaultSendItemText(
                        modifier = Modifier
                            .animateItem(),
                        item = model,
                    )
                }
            }
        }
    }
}

@Composable
private fun SendListFilterScreen(
    modifier: Modifier = Modifier,
    state: SendListState,
) {
    val count = (state.content as? SendListState.Content.Items)?.count
    val filters = state.filters
    val clearFilters = state.clearFilters
    FilterScreen(
        modifier = modifier,
        count = count,
        items = filters,
        onClear = clearFilters,
    )
}

@Composable
private fun SendListFilterButton(
    modifier: Modifier = Modifier,
    state: SendListState,
) {
    val count = (state.content as? SendListState.Content.Items)?.count
    val filters = state.filters
    val clearFilters = state.clearFilters
    val saveFilters = state.saveFilters
    FilterButton(
        modifier = modifier,
        count = count,
        items = filters,
        onClear = clearFilters,
        onSave = saveFilters,
    )
}

@Composable
private fun SendListSortButton(
    modifier: Modifier = Modifier,
    state: SendListState,
) {
    val filters = state.sort
    val clearFilters = state.clearSort
    SortButton(
        modifier = modifier,
        items = filters,
        onClear = clearFilters,
    )
}

@Composable
fun VaultSendItemText(
    modifier: Modifier = Modifier,
    item: SendItem,
) = when (item) {
    is SendItem.Item -> VaultSendItemText(
        modifier = modifier,
        item = item,
    )

    is SendItem.Section -> {
        Section(
            modifier = modifier,
            text = item.text,
            caps = item.caps,
        )
    }

    is SendItem.NoItems -> {
        EmptyView(
            icon = {
                Icon(Icons.Outlined.SearchOff, null)
            },
            text = {
                Text(
                    text = stringResource(Res.string.items_empty_label),
                )
            },
        )
    }
}

@Composable
fun VaultSendItemText(
    modifier: Modifier = Modifier,
    item: SendItem.Item,
) {
    val localState by item.localStateFlow.collectAsState()
    val expiredState = remember(item.source.expirationDate) {
        item.source.expiredFlow
    }.collectAsState(initial = item.source.expired)

    val onClick = localState.selectableItemState.onClick
    // fallback to default
        ?: when (item.action) {
            is SendItem.Item.Action.Go -> item.action.onClick
        }.takeIf { localState.selectableItemState.can }
    val onLongClick = localState.selectableItemState.onLongClick

    val backgroundColor = when {
        localState.selectableItemState.selected -> MaterialTheme.colorScheme.primaryContainer
        localState.openedState.isOpened ->
            MaterialTheme.colorScheme.selectedContainer
                .takeIf { LocalHasDetailPane.current }
                ?: Color.Unspecified

        else -> Color.Unspecified
    }
    FlatItemLayoutExpressive(
        modifier = modifier,
        backgroundColor = backgroundColor,
        content = {
            FlatItemTextContent(
                title = {
                    val title = item.title
                        .takeUnless { it.isEmpty() }
                    if (title != null) {
                        Text(
                            text = title,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                        )
                    } else {
                        Text(
                            text = stringResource(Res.string.empty_value),
                            color = LocalContentColor.current
                                .combineAlpha(DisabledEmphasisAlpha),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                        )
                    }
                },
                text = item.text
                    ?.takeIf { it.isNotEmpty() }
                    ?.let {
                        // composable
                        {
                            Text(
                                text = it,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1,
                            )
                        }
                    },
            )

            if (!item.notes.isNullOrEmpty()) {
                Spacer(
                    modifier = Modifier
                        .height(4.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(MediumEmphasisAlpha),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        modifier = Modifier
                            .width(14.dp),
                        imageVector = Icons.Outlined.KeyVaultNote,
                        contentDescription = null,
                    )
                    Spacer(
                        modifier = Modifier
                            .width(8.dp),
                    )
                    Text(
                        text = item.notes,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            if (item.deletion != null) {
                Spacer(
                    modifier = Modifier
                        .height(4.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(MediumEmphasisAlpha),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            modifier = Modifier
                                .width(14.dp),
                            imageVector = Icons.Outlined.AutoDelete,
                            contentDescription = null,
                        )
                        Spacer(
                            modifier = Modifier
                                .width(8.dp),
                        )
                        Text(
                            text = item.deletion,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    Spacer(
                        modifier = Modifier
                            .width(16.dp),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            modifier = Modifier
                                .width(14.dp),
                            imageVector = Icons.Outlined.KeyVaultView,
                            contentDescription = null,
                        )
                        Spacer(
                            modifier = Modifier
                                .width(8.dp),
                        )
                        Text(
                            text = item.source.accessCount.toString() +
                                    item.source.maxAccessCount?.let { " / $it" }
                                        .orEmpty(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            if (expiredState.value || item.source.disabled) {
                Spacer(
                    modifier = Modifier
                        .height(4.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (item.source.disabled) {
                        SmallInfoBadge(
                            text = stringResource(Res.string.deactivated),
                        )
                    }
                    if (expiredState.value) {
                        SmallInfoBadge(
                            text = stringResource(Res.string.expired),
                        )
                    }
                }
            }
        },
        leading = {
            SendListItemTextIcon(
                send = item.source,
                item = item,
                expiredState = expiredState,
            )
        },
        trailing = {
            Spacer(modifier = Modifier.width(8.dp))

            val showCheckbox = when {
                localState.selectableItemState.selecting -> true
                else -> false
            }
            Crossfade(
                modifier = Modifier
                    .size(
                        width = 36.dp,
                        height = 36.dp,
                    ),
                targetState = showCheckbox,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (it) {
                        Checkbox(
                            checked = localState.selectableItemState.selected,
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

@Composable
private fun SmallInfoBadge(
    modifier: Modifier = Modifier,
    text: String,
) {
    val elevation = LocalAbsoluteTonalElevation.current
    Text(
        modifier = modifier
            .widthIn(max = 128.dp)
            .background(
                MaterialTheme.colorScheme
                    .surfaceColorAtElevationSemi(elevation + 2.dp),
                MaterialTheme.shapes.small,
            )
            .padding(
                horizontal = 6.dp,
                vertical = 2.dp,
            ),
        text = text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Composable
fun SendListItemTextIcon(
    modifier: Modifier = Modifier,
    send: DSend,
    item: SendItem.Item,
    expiredState: State<Boolean>,
) {
    val active = !send.disabled && !expiredState.value
    val accent = rememberSecretAccentColor(
        accentLight = item.accentLight,
        accentDark = item.accentDark,
    )
    AvatarBuilder(
        modifier = modifier,
        icon = item.icon,
        accent = accent,
        active = active,
        badge = {
            if (item.hasEmailProtection) {
                AvatarBadgeIcon(
                    imageVector = Icons.Outlined.Email,
                )
            }
            if (item.hasPassword) {
                AvatarBadgeIcon(
                    imageVector = Icons.Outlined.Key,
                )
            }
        },
    )
}
