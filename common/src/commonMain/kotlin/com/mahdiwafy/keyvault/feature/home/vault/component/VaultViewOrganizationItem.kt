package com.mahdiwafy.keyvault.feature.home.vault.component

import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.ui.FlatItem
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultOrganization

@Composable
fun VaultViewOrganizationItem(
    modifier: Modifier = Modifier,
    item: VaultViewItem.Organization,
) {
    FlatItemSimpleExpressive(
        modifier = modifier,
        shapeState = item.shapeState,
        leading = {
            Icon(
                Icons.Outlined.KeyVaultOrganization,
                null,
            )
        },
        trailing = {
            ChevronIcon()
        },
        title = {
            Text(
                text = item.title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 5,
            )
        },
        onClick = item.onClick,
    )
}
