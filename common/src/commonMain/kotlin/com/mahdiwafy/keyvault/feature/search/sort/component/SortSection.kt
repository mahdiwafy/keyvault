package com.mahdiwafy.keyvault.feature.search.sort.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.feature.home.vault.component.Section

@Composable
fun SortSectionComposable(
    modifier: Modifier = Modifier,
    text: String?,
) {
    Section(
        modifier = modifier,
        text = text,
        // It is a part of a menu, see DropdownMenuItemFlat.
        divider = true,
    )
}
