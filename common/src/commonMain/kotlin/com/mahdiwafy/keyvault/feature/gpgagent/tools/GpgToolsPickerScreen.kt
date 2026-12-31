package com.mahdiwafy.keyvault.feature.gpgagent.tools

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.filepicker.FileDropTargetBox
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.feature.gpgagent.keyserver.search.GpgKeyserverSearchRoute
import com.mahdiwafy.keyvault.feature.home.settings.gpg.GpgSettingsRoute
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.navigationNextEntryOrNull
import com.mahdiwafy.keyvault.feature.twopane.LocalHasDetailPane
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.agent_title
import com.mahdiwafy.keyvault.res.gpg_keyserver_status_title
import com.mahdiwafy.keyvault.res.gpg_tools_drop_file_to_decrypt
import com.mahdiwafy.keyvault.res.gpg_tools_drop_file_to_encrypt
import com.mahdiwafy.keyvault.res.gpg_tools_drop_file_to_sign
import com.mahdiwafy.keyvault.res.gpg_tools_drop_file_to_verify
import com.mahdiwafy.keyvault.res.gpg_tools_header_title
import com.mahdiwafy.keyvault.res.gpg_tools_operation_decrypt_text
import com.mahdiwafy.keyvault.res.gpg_tools_operation_encrypt_text
import com.mahdiwafy.keyvault.res.gpg_tools_operation_sign_text
import com.mahdiwafy.keyvault.res.gpg_tools_operation_verify_text
import com.mahdiwafy.keyvault.res.pref_item_gpg_keyserver_search_text
import com.mahdiwafy.keyvault.res.pref_item_gpg_keyserver_search_title
import com.mahdiwafy.keyvault.res.protocol_gpg
import com.mahdiwafy.keyvault.ui.Avatar
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.grid.GridCard
import com.mahdiwafy.keyvault.ui.grid.ItemGrid
import com.mahdiwafy.keyvault.ui.icons.KeyVaultGpgSearch
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.onSelectedContainer
import com.mahdiwafy.keyvault.ui.theme.selectedContainer
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GpgToolsPickerScreen() {
    val updatedNavigationController by rememberUpdatedState(LocalNavigationController.current)
    GpgToolsPickerScreen(
        operations = GpgToolsOperation.entries,
        onOperationOpen = { operation, file ->
            navigateTo(
                navigationController = updatedNavigationController,
                route = GpgToolsOperationRoute(
                    args = GpgToolsOperationRoute.Args(
                        operation = operation,
                        inputFile = file,
                    ),
                ),
            )
        },
        onKeyserverSearchClick = {
            navigateTo(
                navigationController = updatedNavigationController,
                route = GpgKeyserverSearchRoute,
            )
        },
        onSettingsClick = {
            navigateTo(
                navigationController = updatedNavigationController,
                route = GpgSettingsRoute,
            )
        },
    )
}

private fun navigateTo(
    navigationController: NavigationController,
    route: Route,
) {
    val intent = NavigationIntent.Composite(
        listOf(
            NavigationIntent.PopById(GpgToolsRoute.ROUTER_NAME),
            NavigationIntent.NavigateToRoute(
                route = route,
            ),
        ),
    )
    navigationController.queue(intent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GpgToolsPickerScreen(
    operations: List<GpgToolsOperation>,
    onOperationOpen: (GpgToolsOperation, FilePickerResult?) -> Unit,
    onKeyserverSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        // The grid of operations adds columns.
        maxContentWidth = Dp.Unspecified,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = stringResource(Res.string.gpg_tools_header_title),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                actions = {
                    IconButton(
                        onClick = onSettingsClick,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(
                                Res.string.agent_title,
                                stringResource(Res.string.protocol_gpg),
                            ),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        item("operations") {
            ItemGrid {
                operations.forEach { operation ->
                    GpgOperationCard(
                        operation = operation,
                        onClick = {
                            onOperationOpen(operation, null)
                        },
                        onFileDrop = { file ->
                            onOperationOpen(operation, file)
                        },
                    )
                }
            }
        }
        item("keyserver_section") {
            Section(
                text = stringResource(Res.string.gpg_keyserver_status_title),
            )
        }
        item("keyserver_search") {
            ItemGrid(
                maxColumns = 1,
            ) {
                GpgKeyserverSearchCard(
                    onClick = onKeyserverSearchClick,
                )
            }
        }
        item("bottom_spacer") {
            Spacer(
                modifier = Modifier.height(16.dp),
            )
        }
    }
}

@Composable
private fun GpgKeyserverSearchCard(
    onClick: () -> Unit,
) {
    GpgToolsCard(
        icon = Icons.Outlined.KeyVaultGpgSearch,
        title = stringResource(Res.string.pref_item_gpg_keyserver_search_title),
        text = stringResource(Res.string.pref_item_gpg_keyserver_search_text),
        matchesRoute = { route ->
            route === GpgKeyserverSearchRoute
        },
        onClick = onClick,
    )
}

@Composable
private fun GpgOperationCard(
    operation: GpgToolsOperation,
    onClick: () -> Unit,
    onFileDrop: (FilePickerResult) -> Unit,
) {
    // The grid stretches the cards of a row to the same
    // height, so pass the min constraints to the card.
    FileDropTargetBox(
        text = stringResource(operation.dropText),
        onFileDrop = onFileDrop,
        propagateMinConstraints = true,
    ) {
        GpgToolsCard(
            icon = operation.icon,
            title = textResource(operation.title),
            text = stringResource(operation.summary),
            matchesRoute = { route ->
                route is GpgToolsOperationRoute &&
                        route.args.operation == operation
            },
            onClick = onClick,
        )
    }
}

@Composable
private fun GpgToolsCard(
    icon: ImageVector,
    title: String,
    text: String,
    matchesRoute: (Route) -> Boolean,
    onClick: () -> Unit,
) {
    val selected = LocalHasDetailPane.current &&
            navigationNextEntryOrNull()?.route?.let(matchesRoute) == true
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.selectedContainer
    } else {
        Color.Unspecified
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSelectedContainer
    } else {
        Color.Unspecified
    }
    GridCard(
        modifier = Modifier
            .heightIn(min = 136.dp),
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
        ) {
            Avatar {
                Icon(
                    modifier = Modifier
                        .align(Alignment.Center),
                    imageVector = icon,
                    contentDescription = null,
                )
            }
            Spacer(
                modifier = Modifier
                    .height(16.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(
                modifier = Modifier
                    .height(8.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalContentColor.current.combineAlpha(MediumEmphasisAlpha),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val GpgToolsOperation.summary
    get() = when (this) {
        GpgToolsOperation.ENCRYPT -> Res.string.gpg_tools_operation_encrypt_text
        GpgToolsOperation.DECRYPT -> Res.string.gpg_tools_operation_decrypt_text
        GpgToolsOperation.SIGN -> Res.string.gpg_tools_operation_sign_text
        GpgToolsOperation.VERIFY -> Res.string.gpg_tools_operation_verify_text
    }

private val GpgToolsOperation.dropText
    get() = when (this) {
        GpgToolsOperation.ENCRYPT -> Res.string.gpg_tools_drop_file_to_encrypt
        GpgToolsOperation.DECRYPT -> Res.string.gpg_tools_drop_file_to_decrypt
        GpgToolsOperation.SIGN -> Res.string.gpg_tools_drop_file_to_sign
        GpgToolsOperation.VERIFY -> Res.string.gpg_tools_drop_file_to_verify
    }
