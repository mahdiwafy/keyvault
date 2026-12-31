package com.mahdiwafy.keyvault.feature.keyvaultsync.devices

import com.mahdiwafy.keyvault.common.model.DKeyVaultDevice
import com.mahdiwafy.keyvault.common.model.DKeyVaultPeerStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultRelayStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultRelayStorageStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultTransport
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_status_relay_connected
import com.mahdiwafy.keyvault.res.app_link_status_relay_connecting
import com.mahdiwafy.keyvault.res.app_link_status_relay_failed
import com.mahdiwafy.keyvault.res.app_link_status_relay_incompatible
import com.mahdiwafy.keyvault.res.app_link_status_relay_offline
import com.mahdiwafy.keyvault.res.app_link_status_relay_storage_active
import com.mahdiwafy.keyvault.res.app_link_status_relay_storage_paused
import com.mahdiwafy.keyvault.res.app_link_status_relay_storage_starting
import com.mahdiwafy.keyvault.res.app_link_status_relay_storage_too_large
import com.mahdiwafy.keyvault.res.app_link_status_relay_storage_unsupported
import com.mahdiwafy.keyvault.res.app_link_status_relay_storage_waiting
import com.mahdiwafy.keyvault.res.app_link_status_relay_storage_waiting_plural
import com.mahdiwafy.keyvault.res.app_link_transport_lan
import com.mahdiwafy.keyvault.res.app_link_transport_relay
import com.mahdiwafy.keyvault.res.app_link_transport_stun
import com.mahdiwafy.keyvault.res.app_link_transport_turn
import org.jetbrains.compose.resources.StringResource

/** The name of the [DKeyVaultTransport], as in "Last seen 5m ago via relay". */
val DKeyVaultTransport.textRes: StringResource
    get() = when (this) {
        DKeyVaultTransport.LAN -> Res.string.app_link_transport_lan
        DKeyVaultTransport.STUN -> Res.string.app_link_transport_stun
        DKeyVaultTransport.TURN -> Res.string.app_link_transport_turn
        DKeyVaultTransport.RELAY -> Res.string.app_link_transport_relay
    }

/** The status line of the connection to the relay. */
val DKeyVaultRelayStatus.State.textRes: StringResource
    get() = when (this) {
        DKeyVaultRelayStatus.State.OFFLINE -> Res.string.app_link_status_relay_offline
        DKeyVaultRelayStatus.State.CONNECTING -> Res.string.app_link_status_relay_connecting
        DKeyVaultRelayStatus.State.CONNECTED -> Res.string.app_link_status_relay_connected
        DKeyVaultRelayStatus.State.FAILED -> Res.string.app_link_status_relay_failed
        DKeyVaultRelayStatus.State.INCOMPATIBLE -> Res.string.app_link_status_relay_incompatible
    }

suspend fun TranslatorScope.translateKeyVaultRelayStatus(
    state: DKeyVaultRelayStatus.State,
): String = translate(state.textRes)

/**
 * The status line of relay storage, or `null` while it is off: most devices keep it off,
 * so it says nothing new.
 */
suspend fun TranslatorScope.translateKeyVaultRelayStorageStatus(
    status: DKeyVaultRelayStorageStatus,
    dateFormatter: DateFormatter,
): String? = when (status) {
    DKeyVaultRelayStorageStatus.Off -> null
    DKeyVaultRelayStorageStatus.Unsupported -> translate(Res.string.app_link_status_relay_storage_unsupported)
    is DKeyVaultRelayStorageStatus.Waiting -> when (val count = status.devices.size) {
        // This device's own record does not allow it yet.
        0 -> translate(Res.string.app_link_status_relay_storage_starting)
        1 -> translate(Res.string.app_link_status_relay_storage_waiting, status.devices.single())
        else -> translate(Res.plurals.app_link_status_relay_storage_waiting_plural, count, count)
    }

    DKeyVaultRelayStorageStatus.Active -> translate(Res.string.app_link_status_relay_storage_active)
    is DKeyVaultRelayStorageStatus.Paused -> translate(
        Res.string.app_link_status_relay_storage_paused,
        dateFormatter.formatDateTime(status.until),
    )

    DKeyVaultRelayStorageStatus.TooLarge -> translate(Res.string.app_link_status_relay_storage_too_large)
}

/**
 * How the devices of a sync group are doing, as this device sees them.
 *
 * @property total the other active devices.
 * @property upToDate the other devices that hold the state of this one.
 */
data class KeyVaultDevicesSummary(
    val total: Int,
    val upToDate: Int,
    /** `true` if a peer is connecting or has an open session with changes pending. */
    val pending: Boolean,
    /** `true` if this device was removed from the group. */
    val removed: Boolean,
    /** `true` if only devices that are no longer active removed this one, see [DKeyVaultDevice.removedByRemoved]. */
    val removedByRemoved: Boolean = false,
)

/**
 * How the devices of the group are doing, from the [relay] and the [summary].
 */
fun keyvaultDevicesHealth(
    relay: DKeyVaultRelayStatus.State,
    summary: KeyVaultDevicesSummary,
): KeyVaultDevicesState.Health = when (relay) {
    DKeyVaultRelayStatus.State.FAILED,
    DKeyVaultRelayStatus.State.INCOMPATIBLE,
    -> if (summary.upToDate == 0) {
        KeyVaultDevicesState.Health.ERROR
    } else {
        KeyVaultDevicesState.Health.WARNING
    }

    DKeyVaultRelayStatus.State.CONNECTED -> when {
        summary.pending -> KeyVaultDevicesState.Health.WARNING
        summary.total > 0 && summary.upToDate == summary.total -> KeyVaultDevicesState.Health.OK
        else -> KeyVaultDevicesState.Health.NEUTRAL
    }

    DKeyVaultRelayStatus.State.OFFLINE -> KeyVaultDevicesState.Health.NEUTRAL
    DKeyVaultRelayStatus.State.CONNECTING -> KeyVaultDevicesState.Health.WARNING
}

/** How this device reaches another device of the group, over the [connection]. */
fun keyvaultDeviceHealth(
    connection: DKeyVaultPeerStatus.Connection,
): KeyVaultDevicesState.Health = when (connection) {
    is DKeyVaultPeerStatus.Connection.Connected -> if (connection.upToDate) {
        KeyVaultDevicesState.Health.OK
    } else {
        KeyVaultDevicesState.Health.WARNING
    }

    DKeyVaultPeerStatus.Connection.Connecting,
    DKeyVaultPeerStatus.Connection.Offline,
    -> KeyVaultDevicesState.Health.NEUTRAL
}

fun keyvaultDevicesSummary(
    devices: List<DKeyVaultDevice>,
    peers: Map<String, DKeyVaultPeerStatus>,
    relay: DKeyVaultRelayStatus,
): KeyVaultDevicesSummary {
    val active = devices.filter { !it.revoked }
    val others = active.filter { !it.isThisDevice }
    val connections = others.map { peers[it.id]?.connection }
    return KeyVaultDevicesSummary(
        total = others.size,
        upToDate = connections.count { it is DKeyVaultPeerStatus.Connection.Connected && it.upToDate },
        pending = connections.any {
            it is DKeyVaultPeerStatus.Connection.Connecting ||
                (it is DKeyVaultPeerStatus.Connection.Connected && !it.upToDate)
        },
        removed = relay.revoked || devices.any { it.isThisDevice && it.revoked },
        removedByRemoved = devices.any { it.isThisDevice && it.removedByRemoved },
    )
}
