package com.mahdiwafy.keyvault.feature.duplicates.list

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EdgesensorHigh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.duplicates.DuplicatesRoute
import com.mahdiwafy.keyvault.feature.home.vault.component.VaultListItem
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRoute
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationEntry
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationRouter
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.Compose
import com.mahdiwafy.keyvault.ui.DefaultSelection
import com.mahdiwafy.keyvault.ui.DropdownMenuItemFlat
import com.mahdiwafy.keyvault.ui.DropdownMinWidth
import com.mahdiwafy.keyvault.ui.DropdownScopeImpl
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.KeyVaultDropdownMenu
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.icons.DropdownIcon
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItemAvatar
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterialApi::class,
    ExperimentalFoundationApi::class,
)
@Composable
fun DuplicatesListScreen(
    args: DuplicatesRoute.Args,
) {
    val loadableState = produceDuplicatesListState(args)

    val onSelected = loadableState.getOrNull()?.onSelected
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
        LaunchedEffect(onSelected, childBackStackFlow) {
            childBackStackFlow.collect { backStack ->
                val firstRoute = backStack.firstOrNull()?.route as? VaultViewRoute?
                onSelected?.invoke(firstRoute?.itemId)
            }
        }
    }

    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Column() {
                        Text(
                            text = stringResource(Res.string.watchtower_header_title),
                            style = MaterialTheme.typography.labelSmall,
                            color = LocalContentColor.current
                                .combineAlpha(MediumEmphasisAlpha),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2,
                        )
                        Text(
                            text = stringResource(Res.string.watchtower_item_duplicate_items_title),
                            style = MaterialTheme.typography.titleMedium,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                        )
                    }
                },
                navigationIcon = {
                    NavigationIcon()
                },
                actions = {
                    var isAutofillWindowShowing by remember {
                        mutableStateOf(false)
                    }

                    TextButton(
                        onClick = {
                            isAutofillWindowShowing = true
                        },
                    ) {
                        Column {
                            Text(
                                text = stringResource(Res.string.tolerance),
                            )
                            val textResOrNull =
                                loadableState.getOrNull()?.sensitivity?.title
                            ExpandedIfNotEmpty(
                                valueOrNull = textResOrNull,
                            ) { textRes ->
                                Text(
                                    text = stringResource(textRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LocalContentColor.current
                                        .combineAlpha(MediumEmphasisAlpha),
                                )
                            }
                        }
                        Spacer(
                            modifier = Modifier
                                .width(Dimens.buttonIconPadding),
                        )
                        DropdownIcon()

                        // Inject the dropdown popup to the bottom of the
                        // content.
                        val onDismissRequest = {
                            isAutofillWindowShowing = false
                        }
                        KeyVaultDropdownMenu(
                            expanded = isAutofillWindowShowing,
                            onDismissRequest = onDismissRequest,
                        ) {
                            loadableState.getOrNull()?.sensitivities.orEmpty()
                                .forEachIndexed { index, action ->
                                    DropdownMenuItemFlat(
                                        action = action,
                                    )
                                }
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            val screenState = loadableState.getOrNull()
                ?: return@ScaffoldLazyColumn
            val selectionState = screenState.selectionStateFlow.collectAsState()
            DefaultSelection(
                state = selectionState.value,
            )
        },
    ) {
        loadableState.fold(
            ifLoading = {
                skeletonItems(
                    avatar = SkeletonItemAvatar.LARGE,
                )
            },
            ifOk = { state ->
                val items = state.items
                if (items.isEmpty()) {
                    item("header.empty") {
                        NoItemsPlaceholder()
                    }
                }
                items(
                    items = items,
                    key = { model -> model.id },
                ) { model ->
                    VaultListItem(
                        modifier = Modifier
                            .animateItem(),
                        item = model,
                    )
                }
            },
        )
    }
}

@Composable
private fun NoItemsPlaceholder(
    modifier: Modifier = Modifier,
) {
    EmptySearchView(
        modifier = modifier,
        text = {
            Text(
                text = stringResource(Res.string.duplicates_empty_label),
            )
        },
    )
}
