package com.mahdiwafy.keyvault.feature.home.settings.accounts

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.selection_n_selected
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.icons.SyncIcon
import com.mahdiwafy.keyvault.ui.selection.SelectionBar
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountsSelection(
    selection: AccountListState.Selection?,
) {
    val active = selection != null
    ExpandedIfNotEmpty(
        valueOrNull = selection,
    ) { selection ->
        SelectionBar(
            title = {
                val text = stringResource(Res.string.selection_n_selected, selection.count)
                Text(text, maxLines = 2)
            },
            trailing = {
                val updatedOnSelectAll by rememberUpdatedState(selection.onSelectAll)
                IconButton(
                    enabled = updatedOnSelectAll != null,
                    onClick = {
                        updatedOnSelectAll?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SelectAll,
                        contentDescription = null,
                    )
                }
                IconButton(
                    enabled = selection.onSync != null,
                    onClick = {
                        selection.onSync?.invoke()
                    },
                ) {
                    SyncIcon(rotating = false)
                }
                OptionsButton(
                    actions = selection.actions,
                )
            },
            onClear = selection.onClear,
            items = selection.items,
            // The bar keeps the last selection while it animates
            // out; the popup must not act on it.
            onDeselect = selection.onDeselect
                .takeIf { active },
        )
    }
}