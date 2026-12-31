package com.mahdiwafy.keyvault.feature.keyvaultsync.devices

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_connection_title
import com.mahdiwafy.keyvault.res.app_link_relay_how_text
import com.mahdiwafy.keyvault.res.app_link_relay_how_title
import com.mahdiwafy.keyvault.res.app_link_relay_sees_text
import com.mahdiwafy.keyvault.res.app_link_relay_sees_title
import com.mahdiwafy.keyvault.res.save
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.ScaffoldColumn
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> KeyVaultRelayScreen(
    loadableState: Loadable<T>,
    onSave: (() -> Unit)? = null,
    content: @Composable (T) -> Unit,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = stringResource(Res.string.app_link_connection_title),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionState = run {
            val fabState = onSave?.let {
                FabState(
                    onClick = it,
                    model = null,
                )
            }
            rememberUpdatedState(newValue = fabState)
        },
        floatingActionButton = {
            val label = stringResource(Res.string.save)
            DefaultFab(
                modifier = Modifier.semantics { contentDescription = label },
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Save,
                        contentDescription = null,
                    )
                },
                text = { Text(label) },
            )
        },
    ) {
        loadableState.fold(
            ifLoading = {
                repeat(SKELETON_ITEMS) {
                    SkeletonItem()
                }
            },
            ifOk = { state ->
                content(state)
                KeyVaultDevicesInfoSection(notes = relayInfo)
            },
        )
    }
}

private const val SKELETON_ITEMS = 3

/** How the relay is used, and what it learns, a title and a text each. */
private val relayInfo: List<Pair<StringResource, StringResource>>
    get() = listOf(
        Res.string.app_link_relay_how_title to Res.string.app_link_relay_how_text,
        Res.string.app_link_relay_sees_title to Res.string.app_link_relay_sees_text,
    )
