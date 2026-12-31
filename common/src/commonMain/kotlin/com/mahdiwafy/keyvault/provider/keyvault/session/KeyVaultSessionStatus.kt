package com.mahdiwafy.keyvault.provider.keyvault.session

import com.mahdiwafy.keyvault.common.model.DKeyVaultPeerStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultRelayStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultRelayStorageStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultSyncTooLarge
import com.mahdiwafy.keyvault.common.model.DKeyVaultTransport
import com.mahdiwafy.keyvault.feature.p2psync.transport.TransportKind
import com.mahdiwafy.keyvault.feature.p2psync.transport.TransportPath

/**
 * The sync status of one sync group on this device.
 *
 * @property relay the connection of the session to its relay room.
 * @property peers the other active devices of the group, by device id.
 * @property revoked `true` if this device was removed from the group.
 * @property lastError why the last connection attempt failed, for diagnostics.
 * @property tooLarge set while a session finds the local state too large to send.
 * @property storage whether the relay keeps the state of the group for the devices that
 *   are offline.
 */
data class KeyVaultSessionStatus(
    val relay: DKeyVaultRelayStatus.State = DKeyVaultRelayStatus.State.CONNECTING,
    val peers: Map<String, DKeyVaultPeerStatus.Connection> = emptyMap(),
    val revoked: Boolean = false,
    val lastError: String? = null,
    val tooLarge: DKeyVaultSyncTooLarge? = null,
    val storage: DKeyVaultRelayStorageStatus = DKeyVaultRelayStorageStatus.Off,
)

/**
 * Returns how a session over a transport of [kind] reaches the peer; [path] is the one
 * a WebRTC connection settled on, if it did.
 */
internal fun keyvaultTransportOf(
    kind: TransportKind,
    path: TransportPath?,
): DKeyVaultTransport = when (kind) {
    TransportKind.RELAY -> DKeyVaultTransport.RELAY
    TransportKind.WEBRTC -> when (path) {
        TransportPath.RELAY -> DKeyVaultTransport.TURN
        TransportPath.SRFLX -> DKeyVaultTransport.STUN
        TransportPath.HOST,
        null,
        -> DKeyVaultTransport.LAN
    }
}

/** The value of the transport in `p2pPeerState.lastTransport`. */
internal val DKeyVaultTransport.storedValue: String
    get() = when (this) {
        DKeyVaultTransport.LAN -> "lan"
        DKeyVaultTransport.STUN -> "stun"
        DKeyVaultTransport.TURN -> "turn"
        DKeyVaultTransport.RELAY -> "relay"
    }

/** Returns the transport stored in `p2pPeerState.lastTransport`, or `null` if it is unknown. */
internal fun keyvaultTransportOf(value: String): DKeyVaultTransport? = DKeyVaultTransport.entries
    .firstOrNull { it.storedValue == value }
