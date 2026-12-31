@file:OptIn(ExperimentalMaterial3Api::class)

package com.mahdiwafy.keyvault.feature.home.vault.folders

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.feature.EmptyView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.DefaultSelection
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmptyForRow
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.animatedNumberText
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultCipher
import com.mahdiwafy.keyvault.ui.icons.OfflineIcon
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItemPilled
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.badgeContainer
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
fun FoldersScreen(
    args: FoldersRoute.Args,
) {
    val state = foldersScreenState(
        args = args,
    )
    FoldersScreenContent(
        state = state,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FoldersScreenContent(
    state: FoldersState,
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
                    Column {
                        Text(
                            text = state.text ?: stringResource(Res.string.account),
                            style = MaterialTheme.typography.labelSmall,
                            color = LocalContentColor.current
                                .combineAlpha(MediumEmphasisAlpha),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2,
                        )
                        Text(
                            text = state.title ?: stringResource(Res.string.folders),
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
                    val onRename = state.onRename
                    if (onRename != null) {
                        IconButton(
                            onClick = onRename,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(Res.string.rename),
                            )
                        }
                    }
                    OptionsButton(
                        actions = state.actions,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionState = run {
            val fabOnClick = state.onAdd
            val fabState = if (fabOnClick != null) {
                FabState(
                    onClick = fabOnClick,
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
                    Icon(
                        imageVector = Icons.Outlined.CreateNewFolder,
                        contentDescription = null,
                    )
                },
                text = {
                    Text(
                        text = stringResource(Res.string.folder_new),
                    )
                },
            )
        },
        bottomBar = {
            DefaultSelection(
                state = state.selection,
            )
        },
    ) {
        when (val contentState = state.content) {
            is Loadable.Loading -> {
                for (i in 1..3) {
                    item("skeleton.$i") {
                        SkeletonItemPilled()
                    }
                }
            }

            is Loadable.Ok -> {
                val items = contentState.value.items
                val ciphers = contentState.value.ciphers
                if (items.isEmpty() && ciphers == null) {
                    item("empty") {
                        EmptyView(
                            icon = {
                                Icon(Icons.Outlined.FolderOff, null)
                            },
                            text = {
                                Text(
                                    text = stringResource(
                                        if (contentState.value.missing) {
                                            Res.string.error_not_found
                                        } else {
                                            Res.string.folders_empty_label
                                        },
                                    ),
                                )
                            },
                        )
                    }
                }

                items(
                    items = items,
                    key = { it.key },
                ) {
                    FoldersScreenItem(
                        modifier = Modifier
                            .animateItem(),
                        item = it,
                    )
                }

                if (ciphers != null) {
                    item("ciphers.section") {
                        Section(
                            divider = false,
                        )
                    }
                    item("ciphers.button") {
                        FoldersScreenCiphersButton(
                            ciphers = ciphers,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoldersScreenCiphersButton(
    modifier: Modifier = Modifier,
    ciphers: FoldersState.Content.Ciphers,
) {
    val onClick = rememberUpdatedState(ciphers.onClick)
    Button(
        modifier = modifier
            .padding(horizontal = Dimens.buttonHorizontalPadding),
        onClick = {
            onClick.value()
        },
        colors = ButtonDefaults.filledTonalButtonColors(),
        elevation = ButtonDefaults.filledTonalButtonElevation(),
    ) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.badgeContainer,
                ) {
                    Text(
                        text = animatedNumberText(ciphers.count),
                    )
                }
            },
        ) {
            Icon(
                modifier = Modifier
                    .size(ButtonDefaults.IconSize),
                imageVector = Icons.Outlined.KeyVaultCipher,
                contentDescription = null,
            )
        }
        Spacer(
            modifier = Modifier
                .width(24.dp),
        )
        Text(
            text = stringResource(Res.string.items),
        )
    }
}

@Composable
private fun FoldersScreenItem(
    modifier: Modifier = Modifier,
    item: FoldersState.Content.Item,
) = when (item) {
    is FoldersState.Content.Item.Section -> FoldersScreenSectionItem(modifier, item)
    is FoldersState.Content.Item.Folder -> FoldersScreenFolderItem(modifier, item)
}

@Composable
private fun FoldersScreenSectionItem(
    modifier: Modifier = Modifier,
    item: FoldersState.Content.Item.Section,
) {
    Section(
        modifier = modifier,
        text = item.text,
    )
}

@Composable
private fun FoldersScreenFolderItem(
    modifier: Modifier = Modifier,
    item: FoldersState.Content.Item.Folder,
) {
    val backgroundColor =
        if (item.selected) MaterialTheme.colorScheme.primaryContainer else Color.Unspecified
    FlatDropdownSimpleExpressive(
        modifier = modifier,
        backgroundColor = backgroundColor,
        shapeState = item.shapeState,
        dropdown = item.actions,
        leading = {
            FoldersScreenFolderItemBadge(
                foldersCount = item.folders,
                ciphersCount = item.ciphers,
            )
        },
        title = {
            Text(item.title)
        },
        text = if (item.text != null) {
            // composable
            {
                Text(item.text)
            }
        } else {
            null
        },
        trailing = {
            ExpandedIfNotEmptyForRow(
                Unit.takeUnless { item.synced },
                modifier = Modifier
                    .alpha(LocalContentColor.current.alpha),
            ) {
                OfflineIcon(
                    modifier = Modifier
                        .padding(end = 8.dp),
                )
            }
            ExpandedIfNotEmptyForRow(
                Unit.takeIf { !item.selecting },
            ) {
                ChevronIcon()
            }
            ExpandedIfNotEmptyForRow(
                item.selected.takeIf { item.selecting },
            ) { selected ->
                Checkbox(
                    checked = selected,
                    onCheckedChange = null,
                )
            }
        },
        onClick = item.onClick,
        onLongClick = item.onLongClick,
    )
}

@Composable
private fun FoldersScreenFolderItemBadge(
    modifier: Modifier = Modifier,
    foldersCount: Int,
    ciphersCount: Int,
) {
    BadgedBox(
        modifier = modifier,
        badge = {
            val folders = animatedNumberText(foldersCount)
            val ciphers = animatedNumberText(ciphersCount)
            Badge(
                modifier = Modifier,
                containerColor = MaterialTheme.colorScheme.badgeContainer,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(ciphers)
                    if (folders.isNotEmpty() && folders != "0") {
                        Box(
                            modifier = Modifier
                                .width(6.dp),
                        )
                        Text(folders)
                        Icon(
                            modifier = Modifier
                                .size(12.dp),
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = null,
                        )
                    }
                }
            }
        },
    ) {
        val imageVector = Icons.Outlined.Folder
        Icon(
            imageVector = imageVector,
            contentDescription = null,
        )
    }
}
