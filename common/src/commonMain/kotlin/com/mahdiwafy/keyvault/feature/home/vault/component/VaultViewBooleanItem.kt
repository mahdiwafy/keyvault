package com.mahdiwafy.keyvault.feature.home.vault.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.SwitchExpressive
import org.jetbrains.compose.resources.stringResource

@Composable
fun VaultViewSwitchItem(
    modifier: Modifier = Modifier,
    item: VaultViewItem.Switch,
) {
    val valueText = stringResource(if (item.value) Res.string.yes else Res.string.no)
    FlatDropdownSimpleExpressive(
        modifier = modifier,
        // Not a SwitchItem, and not toggleable for a screen
        // reader: a click opens the menu.
        rowModifier = Modifier
            .semantics {
                stateDescription = valueText
            },
        shapeState = item.shapeState,
        content = {
            FlatItemTextContent(
                text = {
                    Text(
                        text = item.title,
                    )
                },
            )
        },
        trailing = {
            // TODO
//            CompositionLocalProvider(
//                LocalMinimumInteractiveComponentEnforcement provides false,
//            ) {
            SwitchExpressive(
                checked = item.value,
                onCheckedChange = null,
            )
//            }
        },
        dropdown = item.dropdown,
    )
}
