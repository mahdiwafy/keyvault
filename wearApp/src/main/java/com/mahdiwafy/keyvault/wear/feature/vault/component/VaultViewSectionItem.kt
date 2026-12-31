package com.mahdiwafy.keyvault.wear.feature.vault.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.material3.SurfaceTransformation
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.wear.ui.WearSectionHeader
import com.mahdiwafy.keyvault.wear.ui.WearSectionHeaderEmptyBehavior

@Composable
fun WearVaultViewSectionItem(
    modifier: Modifier = Modifier,
    item: VaultViewItem.Section,
    transformation: SurfaceTransformation? = null,
) {
    WearSectionHeader(
        title = item.text,
        modifier = modifier,
        emptyBehavior = WearSectionHeaderEmptyBehavior.Spacer4,
        transformation = transformation,
    )
}
