package com.mahdiwafy.keyvault.feature.gpgagent.keyserver.search

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.mahdiwafy.keyvault.common.model.GpgKeyserverConfig
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.qr.ScanQrButton
import com.mahdiwafy.keyvault.feature.search.list.SearchListScaffold
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryBrowserButton
import com.mahdiwafy.keyvault.feature.servicedirectory.serviceDirectorySkeleton
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import org.jetbrains.compose.resources.stringResource

@Composable
fun GpgKeyserverSearchScreen() {
    val loadableState = produceGpgKeyserverSearchState()
    GpgKeyserverSearchScreen(
        loadableState = loadableState,
    )
}

@Composable
fun GpgKeyserverSearchScreen(
    loadableState: Loadable<GpgKeyserverSearchState>,
) {
    val state = loadableState.getOrNull()
    SearchListScaffold(
        loadableState = loadableState,
        title = stringResource(Res.string.gpg_keyserver_search_header_title),
        searchPlaceholder = stringResource(Res.string.gpg_keyserver_search_placeholder),
        errorText = stringResource(Res.string.gpg_keyserver_search_error_text),
        itemKey = { it.key },
        toolbarActions = {
            ServiceDirectoryBrowserButton(
                url = state?.keyserverUrl ?: GpgKeyserverConfig.DEFAULT_URL,
            )
        },
        searchTrailing = {
            ScanQrButton(
                onValueChange = state?.onScanned,
            )
        },
        skeleton = {
            serviceDirectorySkeleton()
        },
        noItems = { searching ->
            NoItemsPlaceholder(
                hasQuery = searching,
            )
        },
    ) { item ->
        KeyItem(
            modifier = Modifier.animateItem(),
            item = item,
        )
    }
}

@Composable
private fun NoItemsPlaceholder(
    hasQuery: Boolean,
) {
    EmptySearchView(
        text = {
            Text(
                text = stringResource(
                    if (hasQuery) {
                        Res.string.gpg_keyserver_search_empty_label
                    } else {
                        Res.string.gpg_keyserver_search_empty_query_label
                    },
                ),
            )
        },
    )
}

@Composable
private fun KeyItem(
    modifier: Modifier,
    item: GpgKeyserverSearchState.Item,
) {
    FlatDropdownSimpleExpressive(
        modifier = modifier,
        shapeState = item.shapeState,
        dropdown = item.dropdown,
        leading = {
            IconBox(Icons.Outlined.Key)
        },
        title = {
            Text(
                text = item.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        text = {
            Text(
                text = item.description,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailing = {
            if (item.result.revoked) {
                Text(
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                    text = stringResource(Res.string.gpg_keyserver_search_revoked_label),
                )
            } else if (item.result.publicKeyArmored == null) {
                Text(
                    color = LocalContentColor.current.combineAlpha(0.64f),
                    style = MaterialTheme.typography.labelMedium,
                    text = stringResource(Res.string.gpg_keyserver_search_index_label),
                )
            }
        },
    )
}
