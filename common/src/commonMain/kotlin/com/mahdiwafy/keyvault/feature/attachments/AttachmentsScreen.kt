package com.mahdiwafy.keyvault.feature.attachments

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.attachments.compose.ItemAttachment
import com.mahdiwafy.keyvault.feature.watchtower.WatchtowerFilterButton
import com.mahdiwafy.keyvault.feature.watchtower.WatchtowerFilterScreen
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.twopane.TwoPaneScreen
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.DefaultSelection
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.SmallToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
fun AttachmentsScreen() {
    val loadableState = produceAttachmentsScreenState()
    val scrollBehavior = ToolbarBehavior.behavior()
    TwoPaneScreen(
        header = { modifier ->
            SmallToolbar(
                modifier = modifier,
                title = {
                    Text(
                        text = stringResource(Res.string.downloads),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
            )

            SideEffect {
                if (scrollBehavior.state.heightOffsetLimit != 0f) {
                    scrollBehavior.state.heightOffsetLimit = 0f
                }
            }
        },
        detail = { modifier ->
            WatchtowerFilterScreen(
                modifier = modifier,
                items = loadableState.getOrNull()?.filter?.items.orEmpty(),
                onClear = loadableState.getOrNull()?.filter?.onClear,
            )
        },
    ) { modifier, tabletUi ->
        AttachmentsScreen(
            modifier = modifier,
            state = loadableState,
            tabletUi = tabletUi,
            scrollBehavior = scrollBehavior,
        )
    }
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterialApi::class,
)
@Composable
fun AttachmentsScreen(
    modifier: Modifier,
    state: Loadable<AttachmentsState>,
    tabletUi: Boolean,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    ScaffoldLazyColumn(
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            if (tabletUi) {
                return@ScaffoldLazyColumn
            }

            LargeToolbar(
                title = {
                    Text(
                        text = stringResource(Res.string.downloads),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                actions = {
                    WatchtowerFilterButton(
                        items = state.getOrNull()?.filter?.items.orEmpty(),
                        onClear = state.getOrNull()?.filter?.onClear,
                        onSave = state.getOrNull()?.filter?.onSave,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            val selectionOrNull = state.getOrNull()?.selection
            DefaultSelection(
                state = selectionOrNull,
            )
        },
    ) {
        when (state) {
            is Loadable.Loading -> {
                skeletonItems()
            }

            is Loadable.Ok -> {
                val items = state.getOrNull()?.items.orEmpty()
                if (items.isEmpty()) {
                    item("header.empty") {
                        NoItemsPlaceholder()
                    }
                }

                items(items, key = { it.key }) { item ->
                    Item(
                        modifier = Modifier
                            .animateItem(),
                        item = item,
                    )
                }
            }
        }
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
                text = stringResource(Res.string.downloads_empty_label),
            )
        },
    )
}

@Composable
private fun Item(
    modifier: Modifier,
    item: AttachmentsState.Item,
) = when (item) {
    is AttachmentsState.Item.Section ->
        ItemSection(
            modifier = modifier,
            item = item,
        )

    is AttachmentsState.Item.Attachment ->
        ItemAttachment(
            modifier = modifier,
            item = item.item,
            shapeState = item.shapeState,
        )
}

@Composable
private fun ItemSection(
    modifier: Modifier,
    item: AttachmentsState.Item.Section,
) {
    Section(
        modifier = modifier,
        text = item.name,
    )
}
