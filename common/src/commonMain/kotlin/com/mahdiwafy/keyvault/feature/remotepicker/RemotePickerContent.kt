package com.mahdiwafy.keyvault.feature.remotepicker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.feature.EmptyView
import com.mahdiwafy.keyvault.feature.ErrorView
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.filepicker.humanReadableByteCountSI
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.itemGroup
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.create_database
import com.mahdiwafy.keyvault.res.database_name
import com.mahdiwafy.keyvault.res.retry
import com.mahdiwafy.keyvault.res.select_file
import com.mahdiwafy.keyvault.res.webdav_picker_choose_folder
import com.mahdiwafy.keyvault.res.webdav_picker_empty
import com.mahdiwafy.keyvault.res.webdav_picker_error
import com.mahdiwafy.keyvault.res.webdav_picker_refresh
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.FabScope
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.FlatTextField
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.breadcrumbsItem
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RemotePickerContent(
    state: RemotePickerState,
    mode: RemotePickerMode,
    title: String,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    val fabState = when (mode) {
        RemotePickerMode.OpenKeePassDatabase -> null
        else -> FabState(
            onClick = state.onConfirm,
            model = null,
        )
    }
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        floatingActionState = rememberUpdatedState(fabState),
        floatingActionButton = {
            RemotePickerFab(mode)
        },
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = title,
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                actions = {
                    IconButton(
                        onClick = state.onRefresh,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(
                                Res.string.webdav_picker_refresh,
                            ),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        remotePickerBody(state)
    }
}

@Composable
private fun FabScope.RemotePickerFab(
    mode: RemotePickerMode,
) {
    DefaultFab(
        icon = {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
            )
        },
        text = {
            Text(
                text = stringResource(
                    when (mode) {
                        RemotePickerMode.SelectFolder ->
                            Res.string.webdav_picker_choose_folder

                        RemotePickerMode.CreateKeePassDatabase ->
                            Res.string.create_database

                        RemotePickerMode.OpenKeePassDatabase ->
                            Res.string.select_file
                    },
                ),
            )
        },
    )
}

private fun LazyListScope.remotePickerBody(
    state: RemotePickerState,
) {
    breadcrumbsItem(
        breadcrumbs = state.breadcrumbs,
    )
    remotePickerFileName(state)
    remotePickerDirectoryContent(
        content = state.content,
        onRefresh = state.onRefresh,
    )
    item("bottom.spacer") {
        Spacer(
            modifier = Modifier
                .height(80.dp),
        )
    }
}

private fun LazyListScope.remotePickerFileName(
    state: RemotePickerState,
) {
    val fileNameState = state.fileName
        ?: return
    item("filename") {
        val error = state.fileNameError?.let { remotePickerFileNameErrorText(it) }
        FlatTextField(
            modifier = Modifier
                .padding(horizontal = Dimens.fieldHorizontalPadding),
            label = stringResource(Res.string.database_name),
            value = TextFieldModel(
                text = fileNameState.value,
                error = error,
                onChange = fileNameState::value::set,
            ),
            shapeState = ShapeState.ALL,
            singleLine = true,
            clearButton = true,
        )
    }
    item("filename.spacer") {
        Spacer(
            modifier = Modifier
                .height(8.dp),
        )
    }
}

@Composable
private fun remotePickerFileNameErrorText(
    error: RemotePickerState.FileNameError,
): String {
    val (res, args) = error.messageRes()
    return stringResource(res, *args)
}

private fun LazyListScope.remotePickerDirectoryContent(
    content: Loadable<Either<Throwable, List<RemotePickerState.Item>>>,
    onRefresh: () -> Unit,
) {
    content.fold(
        ifLoading = {
            skeletonItems()
        },
        ifOk = { result ->
            result.fold(
                ifLeft = { exception ->
                    item("error") {
                        RemotePickerError(
                            message = exception.message
                                ?: stringResource(Res.string.webdav_picker_error),
                            onRetry = onRefresh,
                        )
                    }
                },
                ifRight = { items ->
                    remotePickerDirectoryItems(items)
                },
            )
        },
    )
}

private fun LazyListScope.remotePickerDirectoryItems(
    items: List<RemotePickerState.Item>,
) {
    if (items.isEmpty()) {
        item("empty") {
            EmptyView(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                text = {
                    Text(
                        text = stringResource(Res.string.webdav_picker_empty),
                    )
                },
            )
        }
    }
    itemGroup(
        items = items,
        key = { it.key },
    ) { item ->
        RemotePickerItem(
            item = item,
        )
    }
}

@Composable
private fun RemotePickerItem(
    item: RemotePickerState.Item,
) {
    val enabled = item.onClick != null
    FlatItemSimpleExpressive(
        title = {
            Text(
                text = item.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        text = item.size
            ?.takeUnless { item.isFolder }
            ?.let { size ->
                {
                    Text(
                        text = humanReadableByteCountSI(size),
                    )
                }
            },
        leading = {
            Icon(
                imageVector = if (item.isFolder) {
                    Icons.Outlined.Folder
                } else {
                    Icons.Outlined.Description
                },
                contentDescription = null,
            )
        },
        onClick = item.onClick,
        enabled = enabled,
    )
}

/** A list that could not load, and a button that loads it again. */
@Composable
internal fun RemotePickerError(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ErrorView(
            text = {
                Text(
                    text = message,
                )
            },
        )
        Button(
            onClick = onRetry,
        ) {
            Text(
                text = stringResource(Res.string.retry),
            )
        }
    }
}
