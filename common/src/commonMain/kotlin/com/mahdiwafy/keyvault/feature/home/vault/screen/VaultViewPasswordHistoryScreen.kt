package com.mahdiwafy.keyvault.feature.home.vault.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import com.mahdiwafy.keyvault.feature.EmptyView
import com.mahdiwafy.keyvault.feature.home.vault.component.VaultPasswordHistoryItem
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultPasswordHistoryItem
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.DefaultSelection
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonText
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource
import kotlinx.collections.immutable.ImmutableList

private const val SKELETON_ITEMS_COUNT = 2

@Composable
fun VaultViewPasswordHistoryScreen(
    itemId: String,
) {
    val state = vaultViewPasswordHistoryScreenState(
        itemId = itemId,
    )
    VaultViewPasswordHistoryScreen(
        state = state,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VaultViewPasswordHistoryScreen(
    state: VaultViewPasswordHistoryState,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    ToolbarTitle(
                        state = state,
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                actions = {
                    val actions =
                        (state.content as? VaultViewPasswordHistoryState.Content.Cipher)?.actions.orEmpty()
                    OptionsButton(
                        actions = actions,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            val selectionOrNull =
                (state.content as? VaultViewPasswordHistoryState.Content.Cipher)?.selection
            DefaultSelection(
                state = selectionOrNull,
            )
        },
    ) {
        when (state.content) {
            is VaultViewPasswordHistoryState.Content.Loading -> {
                // Show a bunch of skeleton items, so it makes an impression of a
                // fully loaded screen.
                populateItemsSkeleton()
            }

            is VaultViewPasswordHistoryState.Content.Cipher -> {
                populateItemsContent(
                    items = state.content.items,
                )
            }

            else -> {
                // Do nothing.
            }
        }
    }
}

private fun LazyListScope.populateItemsSkeleton() {
    skeletonItems(
        count = SKELETON_ITEMS_COUNT,
    )
}

private fun LazyListScope.populateItemsContent(
    items: ImmutableList<VaultPasswordHistoryItem>,
) {
    if (items.isEmpty()) {
        item("empty") {
            EmptyView()
        }
    }
    items(
        items = items,
        key = { model -> model.id },
    ) { model ->
        VaultPasswordHistoryItem(
            item = model,
        )
    }
}

@Composable
private fun ToolbarTitle(
    state: VaultViewPasswordHistoryState,
) = Column {
    when (state.content) {
        is VaultViewPasswordHistoryState.Content.Loading -> {
            SkeletonText(
                modifier = Modifier
                    .fillMaxWidth(0.33f),
                style = MaterialTheme.typography.labelSmall,
                emphasis = MediumEmphasisAlpha,
            )
        }

        is VaultViewPasswordHistoryState.Content.Cipher -> {
            val name = state.content.data.name
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
        }

        is VaultViewPasswordHistoryState.Content.NotFound -> {
            Text(
                text = "Not found",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
    Text(
        text = stringResource(Res.string.passwordhistory_header_title),
        style = MaterialTheme.typography.titleMedium,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}
