package com.mahdiwafy.keyvault.feature.home.vault.link

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.dialog.Dialog
import com.mahdiwafy.keyvault.feature.dialog.DialogSearchTextField
import com.mahdiwafy.keyvault.feature.home.vault.component.CompactVaultItem
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.focus.arrowKeyFocusNavigation
import com.mahdiwafy.keyvault.ui.focus.focusFirstResultOnDown
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import org.jetbrains.compose.resources.stringResource

@Composable
fun CipherLinkPickerScreen(
    args: CipherLinkPickerRoute.Args,
    transmitter: RouteResultTransmitter<CipherLinkPickerResult>,
) {
    val state = produceCipherLinkPickerState(
        args = args,
        transmitter = transmitter,
    )
    Dialog(
        icon = icon(Icons.Outlined.Link),
        title = {
            Text(stringResource(Res.string.cipher_link_picker_title))
        },
        contentScrollable = false,
        content = {
            CipherLinkPickerItems(
                query = state.query,
                items = state.items,
                emptyText = stringResource(Res.string.items_empty_label),
            )
        },
        actions = {
            val updatedOnDeny by rememberUpdatedState(state.onDeny)
            TextButton(
                enabled = updatedOnDeny != null,
                onClick = {
                    updatedOnDeny?.invoke()
                },
            ) {
                Text(stringResource(Res.string.close))
            }
        },
    )
}

internal val CipherLinkPickerListMaxHeight = 440.dp

/** Searches the items to pick from. */
@Composable
internal fun CipherLinkPickerItems(
    query: TextFieldModel,
    items: List<CipherLinkPickerState.Item>,
    emptyText: String,
) {
    val listState = rememberLazyListState()
    val firstResult = remember { FocusRequester() }
    Column(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        DialogSearchTextField(
            modifier = Modifier.focusFirstResultOnDown(listState, firstResult, items.indices.firstOrNull()),
            value = query,
            placeholder = stringResource(Res.string.vault_main_search_placeholder),
        )
        Spacer(Modifier.height(4.dp))
        if (items.isEmpty()) {
            Text(
                modifier = Modifier
                    .padding(horizontal = Dimens.horizontalPadding),
                text = emptyText,
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
            )
            Spacer(Modifier.height(16.dp))
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .arrowKeyFocusNavigation()
                    .fillMaxWidth()
                    .heightIn(max = CipherLinkPickerListMaxHeight),
            ) {
                items(
                    items = items,
                    key = { item -> item.presentation.source.id },
                ) { item ->
                    CompactVaultItem(
                        modifier = if (item === items.first()) Modifier.focusRequester(firstResult) else Modifier,
                        item = item.presentation,
                        trailing = {
                            ChevronIcon()
                        },
                        onClick = item.onClick,
                    )
                }
            }
        }
    }
}
