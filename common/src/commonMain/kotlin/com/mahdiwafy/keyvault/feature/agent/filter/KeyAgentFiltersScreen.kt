package com.mahdiwafy.keyvault.feature.agent.filter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.search.filter.FilterItems
import com.mahdiwafy.keyvault.feature.search.filter.component.VaultHomeScreenFilterPaneNumberOfItems
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.agent_filters_note_save_to_apply
import com.mahdiwafy.keyvault.res.agent_filters_title
import com.mahdiwafy.keyvault.res.save
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.DisabledEmphasisAlpha
import com.mahdiwafy.keyvault.ui.FabScope
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.ScaffoldColumn
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KeyAgentFiltersScreen(
    protocol: StringResource,
    state: Loadable<KeyAgentFiltersState>,
) {
    val editor = state.getOrNull()
    val scrollBehavior = ToolbarBehavior.behavior()
    val fabState = editor?.let { FabState(onClick = it.onSave, model = null) }

    ScaffoldColumn(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = { Text(stringResource(Res.string.agent_filters_title, stringResource(protocol))) },
                navigationIcon = { NavigationIcon() },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionState = rememberUpdatedState(fabState),
        floatingActionButton = {
            if (editor != null) {
                FilterActions(onReset = editor.onReset)
            }
        },
    ) {
        if (editor == null) return@ScaffoldColumn
        Text(
            modifier = Modifier.padding(horizontal = Dimens.contentPadding, vertical = 8.dp),
            text = stringResource(Res.string.agent_filters_note_save_to_apply),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        VaultHomeScreenFilterPaneNumberOfItems(count = editor.count)
        FilterItems(items = editor.filters)
    }
}

@Composable
private fun FabScope.FilterActions(onReset: (() -> Unit)?) {
    val resetOnClick by rememberUpdatedState(onReset)
    val resetAlpha = if (onReset != null) 1f else DisabledEmphasisAlpha
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SmallFloatingActionButton(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.combineAlpha(resetAlpha),
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer.combineAlpha(resetAlpha),
            onClick = { resetOnClick?.invoke() },
        ) {
            Icon(
                imageVector = Icons.Outlined.Clear,
                contentDescription = null,
            )
        }
        DefaultFab(
            icon = { IconBox(main = Icons.Outlined.Save) },
            text = { Text(stringResource(Res.string.save)) },
        )
    }
}
