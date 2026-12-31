package com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultSyncRouteState
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_how_sync_title
import com.mahdiwafy.keyvault.res.native_devices_how_sync_text
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.time.Instant

// What the tests of the sync screen show on it.

/** Another device, [connected] now or as its [statusText] or [lastSeen] says. */
internal fun syncDevice(
    label: String,
    platform: String = "linux",
    connected: Boolean = false,
    statusText: String? = null,
    lastSeen: Instant? = null,
    changes: String? = null,
    oldest: Instant? = null,
) = NativeSyncDevice(
    device = KeyVaultDevicesState.Device(
        id = label,
        label = label,
        platform = platform,
        fingerprint = "12ab 34cd",
        isThisDevice = false,
        addedText = null,
        health = if (connected) KeyVaultDevicesState.Health.OK else KeyVaultDevicesState.Health.NEUTRAL,
        statusText = statusText,
        lastSeen = lastSeen?.let { KeyVaultDevicesState.LastSeen(at = it, transportText = null) },
        onRemove = null,
        dropdown = persistentListOf(),
    ),
    changes = changes,
    oldest = oldest,
)

/** One reason changes wait on this device. */
internal val syncWaiting = NativeAccountSyncState.Waiting(
    key = "key",
    icon = Icons.Outlined.Key,
    title = "Waiting for a key",
    text = "KeyVault can apply changes once the key arrives.",
    count = "2 changes",
)

internal fun syncMailbox(at: Instant? = null) = NativeAccountSyncState.Mailbox(
    health = KeyVaultDevicesState.Health.OK,
    title = "Nothing new",
    text = null,
    at = at,
)

internal fun syncState(
    devices: List<NativeSyncDevice>,
    waiting: List<NativeAccountSyncState.Waiting> = emptyList(),
    mailbox: NativeAccountSyncState.Mailbox? = null,
    onAddDevice: (() -> Unit)? = null,
): NativeAccountSyncState {
    val connected = devices.any { it.device.health == KeyVaultDevicesState.Health.OK }
    val health = if (connected) KeyVaultDevicesState.Health.OK else KeyVaultDevicesState.Health.NEUTRAL
    return NativeAccountSyncState(
        route = KeyVaultSyncRouteState(
            thisPlatform = "linux",
            thisLabel = "This device",
            relayLabel = "KeyVault",
            relayHealth = KeyVaultDevicesState.Health.OK,
            peerPlatforms = devices.map { it.device.platform.orEmpty() }.toImmutableList(),
            peersLabel = if (devices.isEmpty()) "No other device" else "${devices.size} devices",
            peersHealth = health,
            sending = false,
            sendingToPeers = false,
            receiving = false,
            busy = false,
        ),
        health = health,
        title = if (devices.isEmpty()) "Only on this device" else "In sync",
        text = null,
        peersText = null,
        lastExchangeAt = null,
        relay = NativeAccountSyncState.Relay(
            name = "KeyVault",
            health = KeyVaultDevicesState.Health.OK,
            status = "Connected to the relay",
            error = null,
        ),
        onRelaySettings = {},
        devices = devices.toImmutableList(),
        waiting = waiting.toImmutableList(),
        mailbox = mailbox,
        notes = persistentListOf(Res.string.app_link_how_sync_title to Res.string.native_devices_how_sync_text),
        syncing = false,
        onSyncNow = {},
        onAddDevice = onAddDevice,
    )
}
