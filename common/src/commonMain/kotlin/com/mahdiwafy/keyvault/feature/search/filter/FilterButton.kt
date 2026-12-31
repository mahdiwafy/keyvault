package com.mahdiwafy.keyvault.feature.search.filter

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.feature.search.component.DropdownButton
import com.mahdiwafy.keyvault.feature.search.filter.component.VaultHomeScreenFilterPaneNumberOfItems
import com.mahdiwafy.keyvault.feature.search.filter.model.FilterItemModel
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun FilterButton(
    modifier: Modifier = Modifier,
    count: Int?,
    items: List<FilterItemModel>,
    onClear: (() -> Unit)?,
    onSave: (() -> Unit)?,
) {
    DropdownButton(
        modifier = modifier,
        icon = Icons.Outlined.FilterAlt,
        title = stringResource(Res.string.filter_header_title),
        items = items,
        onClear = onClear,
        onSave = onSave,
    ) {
        VaultHomeScreenFilterPaneNumberOfItems(
            count = count,
        )

        FilterItems(
            items = items,
            predicate = {
                !it.id.startsWith("custom")
            },
        )
    }
}
