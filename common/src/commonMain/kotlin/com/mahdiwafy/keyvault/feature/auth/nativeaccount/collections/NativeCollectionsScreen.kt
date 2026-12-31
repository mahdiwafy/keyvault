package com.mahdiwafy.keyvault.feature.auth.nativeaccount.collections

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.home.vault.component.itemGroup
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.collections
import com.mahdiwafy.keyvault.res.native_collection_new_title
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NativeCollectionsScreen(accountId: String) {
    val loadableState = produceNativeCollectionsScreenState(
        accountId = accountId,
    )
    NativeCollectionsContent(
        loadableState = loadableState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NativeCollectionsContent(loadableState: Loadable<NativeCollectionsState>) {
    val scrollBehavior = ToolbarBehavior.behavior()
    val state = loadableState.getOrNull()
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = stringResource(Res.string.collections),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionState = rememberUpdatedState(
            newValue = state?.onCreate?.let { onCreate ->
                FabState(
                    onClick = onCreate,
                    model = null,
                )
            },
        ),
        floatingActionButton = {
            DefaultFab(
                icon = {
                    IconBox(main = Icons.Outlined.Add)
                },
                text = {
                    Text(
                        text = stringResource(Res.string.native_collection_new_title),
                    )
                },
            )
        },
    ) {
        if (state == null) {
            items(2) { SkeletonItem() }
        } else {
            nativeCollectionsBody(state)
        }
    }
}

private fun LazyListScope.nativeCollectionsBody(state: NativeCollectionsState) {
    state.groups.forEach { group ->
        item("group.${group.id}") {
            Section(text = group.title)
        }
        itemGroup(group.rows, key = { it.id }) { row ->
            NativeCollectionItem(
                collection = row,
            )
        }
    }
    state.emptyText?.let { text ->
        item("empty") {
            FlatItemSimpleExpressive(
                elevation = 1.dp,
                title = { Text(text) },
                enabled = true,
            )
        }
    }
}
