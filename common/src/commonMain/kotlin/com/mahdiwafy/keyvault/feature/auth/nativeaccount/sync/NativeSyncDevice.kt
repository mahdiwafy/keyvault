package com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeDeviceState
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.native_sync_changes_plural
import kotlinx.collections.immutable.persistentListOf
import kotlin.time.Instant

/**
 * Another device of a native account, as the sync popup and the account's sync screen list it, and
 * what waits to be sent to it: [changes], for example "12 changes", the [oldest] written when; both
 * `null` where nothing does.
 */
@Immutable
data class NativeSyncDevice(
    val device: KeyVaultDevicesState.Device,
    val changes: String?,
    val oldest: Instant?,
)

/**
 * Every device this device syncs with, a guest's too: first those that changes wait for, most
 * first, then the connected ones, then the others by when this device last met them, the latest
 * first and those it never met last. Equal ones stay in the order of the [model]'s peers.
 */
internal suspend fun RememberStateFlowScope.nativeSyncDevices(model: NativeSyncModel): List<NativeSyncDevice> {
    val waits = model.outgoing.associateBy { it.device }
    val presence = model.presence
    val (waiting, settled) = model.peers.partition { it.row.device in waits }
    val (connected, away) = settled.partition { model.isConnected(it.row.device) }
    val peers = waiting.sortedByDescending { waits.getValue(it.row.device).count } +
        connected +
        away.sortedByDescending { presence[it.row.device]?.lastMet }
    return peers.map { peer ->
        val wait = waits[peer.row.device]
        val device = nativeDeviceState(
            accountId = model.inputs.token.id,
            row = peer.row,
            presence = presence[peer.row.device],
            dropdown = persistentListOf(),
        )
        NativeSyncDevice(
            device = device.copy(label = nativeSyncPeerLabel(peer)),
            changes = wait?.let { translate(Res.plurals.native_sync_changes_plural, it.count, it.count) },
            oldest = wait?.oldest,
        )
    }
}
