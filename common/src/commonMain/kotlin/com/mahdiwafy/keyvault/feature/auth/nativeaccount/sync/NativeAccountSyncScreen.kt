@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.rememberMotionEnabled
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.ItemGroup
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesInfoSection
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesStatus
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesStatusSkeleton
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultRelayItem
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultSyncRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.native_storage_manage
import com.mahdiwafy.keyvault.res.native_storage_section_title
import com.mahdiwafy.keyvault.res.native_sync_add_device
import com.mahdiwafy.keyvault.res.sync
import com.mahdiwafy.keyvault.res.syncstatus_status_syncing
import com.mahdiwafy.keyvault.res.syncstatus_sync_now
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.FabScope
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.ScaffoldColumn
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.SyncIcon
import com.mahdiwafy.keyvault.ui.screenMaxWidth
import com.mahdiwafy.keyvault.ui.time.SharedRelativeTimeClock
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import com.mahdiwafy.keyvault.ui.wizard.WizardPreview
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NativeAccountSyncScreen(accountId: String) {
    val loadableState = produceNativeAccountSyncScreenState(
        accountId = accountId,
    )
    NativeAccountSyncContent(
        loadableState = loadableState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NativeAccountSyncContent(loadableState: Loadable<NativeAccountSyncState>) {
    val scrollBehavior = ToolbarBehavior.behavior()
    val state = loadableState.getOrNull()
    ScaffoldColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = stringResource(Res.string.sync),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
        // Sync now, which waits while a sync runs; none once this device can no longer sync.
        floatingActionState = rememberUpdatedState(
            newValue = state
                ?.takeIf { it.onSyncNow != null || it.syncing }
                ?.let { FabState(onClick = it.onSyncNow, model = null) },
        ),
        floatingActionButton = {
            // Keep the action at the end of the capped content column on desktop.
            BoxWithConstraints {
                val inset = (maxWidth - screenMaxWidth).coerceAtLeast(0.dp)
                Box(Modifier.padding(end = inset)) {
                    SyncFab(syncing = state?.syncing == true)
                }
            }
        },
    ) {
        loadableState.fold(
            ifLoading = { KeyVaultDevicesStatusSkeleton() },
            ifOk = { value ->
                SharedRelativeTimeClock {
                    NativeAccountSyncBody(state = value)
                }
            },
        )
    }
}

@Composable
private fun FabScope.SyncFab(syncing: Boolean) {
    val label = stringResource(
        if (syncing) Res.string.syncstatus_status_syncing else Res.string.syncstatus_sync_now,
    )
    if (syncing) {
        // A non-interactive status has no ripple, elevation or click action.
        Surface(
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = label
                disabled()
            },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ) {
            Row(
                modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SyncIcon(rotating = rememberMotionEnabled())
                if (expanded.value) {
                    Spacer(Modifier.width(12.dp))
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    } else {
        DefaultFab(
            modifier = Modifier.semantics { contentDescription = label },
            icon = { SyncIcon(rotating = false) },
            text = { Text(label) },
        )
    }
}

/**
 * The route, the headline, and the sections: the other devices with what waits to be sent to each,
 * the relay, the activity (the last check of the mailbox, and what waits here, each only where
 * there is something to say), what the account takes here, and how sync works.
 */
@Composable
private fun NativeAccountSyncBody(state: NativeAccountSyncState) {
    KeyVaultDevicesStatus(
        title = state.title,
        text = state.text,
        detail = nativeSyncPeersText(state.peersText, state.lastExchangeAt),
        health = state.health,
    ) {
        KeyVaultSyncRoute(state = state.route)
    }
    NativeAccountSyncAddDevice(onAddDevice = state.onAddDevice)
    NativeAccountSyncDevices(
        devices = state.devices,
    )
    Spacer(Modifier.height(16.dp))
    val relay = state.relay
    KeyVaultRelayItem(
        name = relay.name,
        onClick = state.onRelaySettings,
        health = relay.health,
        status = relay.status.takeUnless { it == state.title },
        error = relay.error.takeUnless { it == state.text },
        iconDescription = relay.status.takeIf { it == state.title },
    )
    NativeAccountSyncActivity(
        state = state,
    )
    val storage = state.storage
    if (storage != null) {
        Section(
            text = stringResource(Res.string.native_storage_section_title),
        )
        ItemGroup {
            item { NativeAccountSyncStorage(storage) }
            state.onManageStorage?.let { manage ->
                item {
                    FlatItemSimpleExpressive(
                        leading = { Icon(Icons.Outlined.Storage, contentDescription = null) },
                        title = { Text(stringResource(Res.string.native_storage_manage)) },
                        trailing = { ChevronIcon() },
                        onClick = manage,
                    )
                }
            }
            state.onAttachmentDownloadsChange?.let { change ->
                item { NativeAttachmentDownloadSetting(state.attachmentDownloads, change) }
            }
        }
    }
    KeyVaultDevicesInfoSection(
        notes = state.notes,
    )
}

/** Adds the account to another device, under the headline of an account that has no other one. */
@Composable
private fun NativeAccountSyncAddDevice(onAddDevice: (() -> Unit)?) {
    if (onAddDevice == null) {
        return
    }
    Spacer(Modifier.height(8.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        FilledTonalButton(
            onClick = onAddDevice,
        ) {
            Icon(
                modifier = Modifier
                    .size(ButtonDefaults.IconSize),
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(
                text = stringResource(Res.string.native_sync_add_device),
            )
        }
    }
}

@Preview
@Composable
private fun NativeAccountSyncLoadingPreview() {
    WizardPreview {
        NativeAccountSyncContent(Loadable.Loading)
    }
}
