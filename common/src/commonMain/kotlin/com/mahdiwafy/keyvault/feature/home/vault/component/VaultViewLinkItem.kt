package com.mahdiwafy.keyvault.feature.home.vault.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.cipher_link_unavailable_title
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.IconBox
import org.jetbrains.compose.resources.stringResource

@Composable
fun VaultViewLinkItem(
    modifier: Modifier = Modifier,
    item: VaultViewItem.Link,
) {
    val presentation = item.presentation
    if (presentation != null) {
        CompactVaultItem(
            modifier = modifier,
            item = presentation,
            elevation = item.elevation,
            shapeState = item.shapeState,
            trailing = {
                ChevronIcon()
            },
            onClick = item.onClick,
        )
        return
    }

    FlatItemSimpleExpressive(
        modifier = modifier,
        elevation = item.elevation,
        shapeState = item.shapeState,
        leading = {
            IconBox(main = Icons.Outlined.ErrorOutline)
        },
        title = {
            Text(stringResource(Res.string.cipher_link_unavailable_title))
        },
    )
}
