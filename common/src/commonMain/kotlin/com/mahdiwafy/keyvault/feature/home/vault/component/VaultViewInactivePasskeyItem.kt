package com.mahdiwafy.keyvault.feature.home.vault.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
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
import com.mahdiwafy.keyvault.ui.theme.info
import com.mahdiwafy.keyvault.ui.theme.infoContainer
import com.mahdiwafy.keyvault.ui.theme.onInfoContainer
import org.jetbrains.compose.resources.stringResource

@Composable
fun VaultViewInactivePasskeyItem(
    modifier: Modifier = Modifier,
    item: VaultViewItem.InactivePasskey,
) {
    val contentColor = MaterialTheme.colorScheme.info
    val backgroundColor = MaterialTheme.colorScheme.infoContainer
        .combineAlpha(DisabledEmphasisAlpha)
    FlatItemSimpleExpressive(
        modifier = modifier,
        shapeState = item.shapeState,
        backgroundColor = backgroundColor,
        contentColor = MaterialTheme.colorScheme.onInfoContainer,
        leading = {
            Icon(
                Icons.Outlined.Info,
                contentDescription = null,
                tint = contentColor,
            )
        },
        title = {
            Text(
                stringResource(Res.string.passkey_available),
                style = MaterialTheme.typography.titleSmall,
            )
        },
        onClick = item.onClick,
    )
}
