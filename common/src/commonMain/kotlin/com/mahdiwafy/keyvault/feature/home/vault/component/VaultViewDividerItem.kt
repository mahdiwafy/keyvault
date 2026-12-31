package com.mahdiwafy.keyvault.feature.home.vault.component

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.util.HorizontalDivider

@Composable
fun VaultViewDividerItem(
    modifier: Modifier = Modifier,
    @Suppress("UnusedParameter")
    item: VaultViewItem.Divider,
) {
    HorizontalDivider(
        modifier = modifier
            .padding(
                horizontal = Dimens.contentPadding,
                vertical = 16.dp,
            ),
    )
}
