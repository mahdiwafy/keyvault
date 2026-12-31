package com.mahdiwafy.keyvault.feature.home.vault.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.DisabledEmphasisAlpha
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.onWarningContainer
import com.mahdiwafy.keyvault.ui.theme.warning
import com.mahdiwafy.keyvault.ui.theme.warningContainer
import org.jetbrains.compose.resources.stringResource

@Composable
fun VaultViewInactiveTotpItem(
    modifier: Modifier = Modifier,
    item: VaultViewItem.InactiveTotp,
) {
    val contentColor = MaterialTheme.colorScheme.warning
    val backgroundColor = MaterialTheme.colorScheme.warningContainer
        .combineAlpha(DisabledEmphasisAlpha)
    FlatDropdownSimpleExpressive(
        modifier = modifier,
        shapeState = item.shapeState,
        backgroundColor = backgroundColor,
        contentColor = MaterialTheme.colorScheme.onWarningContainer,
        leading = {
            Icon(
                Icons.Outlined.Warning,
                contentDescription = null,
                tint = contentColor,
            )
        },
        title = {
            Text(
                text = stringResource(Res.string.twofa_available),
                style = MaterialTheme.typography.titleSmall,
            )
        },
        trailing = item.trailing,
        onClick = item.onClick,
    )
}
