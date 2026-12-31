package com.mahdiwafy.keyvault.feature.keyvaultsync.devices

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

/**
 * The route of a sync, as [KeyVaultSyncRoute] draws it: this device, the relay, and the other
 * devices, and, where it shows it, the direct link between them; how each hop is doing, and which
 * way changes wait to go.
 */
@Immutable
data class KeyVaultSyncRouteState(
    /** The platform of this device, see [com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.keyvaultPlatformIcon]. */
    val thisPlatform: String,
    val thisLabel: String,
    /** For example "KeyVault relay". */
    val relayLabel: String,
    /** How this device reaches the relay. */
    val relayHealth: KeyVaultDevicesState.Health,
    /** The platforms of the other devices; empty where there are none. */
    val peerPlatforms: ImmutableList<String>,
    /** For example "3 devices". */
    val peersLabel: String,
    /**
     * How this device reaches the other devices: OK while a session runs with one at least, by
     * whatever path; a session may run without the relay. The hop from the relay to them shows it.
     */
    val peersHealth: KeyVaultDevicesState.Health,
    /**
     * How this device reaches the other devices directly; `null` where the route does not show it.
     * With it, the route is a triangle: the relay above, and the direct link that carries the
     * changes between this device and the others.
     */
    val directHealth: KeyVaultDevicesState.Health? = null,
    /** Changes wait to go from this device to the others. */
    val sending: Boolean,
    /** A connected peer is among the recipients. Other changes can still go to the relay. */
    val sendingToPeers: Boolean,
    /** Changes that came wait on this device for what comes after them. */
    val receiving: Boolean,
    /** A sync runs now: changes go both ways. */
    val busy: Boolean,
)
