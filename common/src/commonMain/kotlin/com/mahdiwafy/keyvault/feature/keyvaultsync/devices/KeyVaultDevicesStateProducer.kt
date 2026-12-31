package com.mahdiwafy.keyvault.feature.keyvaultsync.devices

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Delete
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DKeyVaultDevice
import com.mahdiwafy.keyvault.common.model.DKeyVaultPeerStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultRelayStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultRelayStorageStatus
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByPasswordUseCase
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.auth.keyvault.awaitKeyVaultAuthorityPassword
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.pairingMethodActions
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.awaitConfirmation
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_device_added_by
import com.mahdiwafy.keyvault.res.app_link_device_added_on
import com.mahdiwafy.keyvault.res.app_link_device_behind_via
import com.mahdiwafy.keyvault.res.app_link_device_connected_via
import com.mahdiwafy.keyvault.res.app_link_device_never_seen
import com.mahdiwafy.keyvault.res.app_link_remove_confirm_added_text
import com.mahdiwafy.keyvault.res.app_link_remove_confirm_readd_note
import com.mahdiwafy.keyvault.res.app_link_remove_confirm_title
import com.mahdiwafy.keyvault.res.app_link_status_devices_up_to_date_plural
import com.mahdiwafy.keyvault.res.native_sync_connecting
import com.mahdiwafy.keyvault.res.remove
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

/** A device the screen lists, with its "added" text, which only changes with the devices. */
private data class KeyVaultListedDevice(
    val device: DKeyVaultDevice,
    val addedText: String,
)

private data class KeyVaultDevicesSnapshot(
    val devices: List<DKeyVaultDevice>,
    /** The active devices and this one, this one first. */
    val listed: List<KeyVaultListedDevice>,
    val peers: Map<String, DKeyVaultPeerStatus>,
    val relay: DKeyVaultRelayStatus,
    val storage: DKeyVaultRelayStorageStatus?,
)

/**
 * The devices of the sync group of the [target].
 *
 * @param getCanAddDevice emits whether this device may add devices; adding may need Premium.
 */
@Suppress("LongMethod", "LongParameterList") // One action per device menu item and per dialog.
suspend fun RememberStateFlowScope.keyvaultDevicesStateProducer(
    target: KeyVaultDevicesTarget,
    useCases: KeyVaultDevicesUseCases,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
    confirmAccessByPassword: ConfirmAccessByPasswordUseCase,
    getCanAddDevice: () -> Flow<Boolean>,
): Flow<Loadable<KeyVaultDevicesState>> {
    val groupId = target.groupId
    val texts = target.texts
    val stateTexts = KeyVaultDevicesState.Texts(
        addDeviceTitle = translate(texts.addDeviceTitle),
        leaveTitle = translate(texts.leaveTitle),
        leaveText = translate(texts.leaveText),
    )
    val actionExecutor = screenExecutor()

    suspend fun onRemove(device: DKeyVaultDevice, devices: List<DKeyVaultDevice>) {
        val io = awaitRemovalIo(
            device = device,
            devices = devices,
            text = translate(texts.removeConfirmText, device.label),
            useCases = useCases,
            groupId = groupId,
            dateFormatter = dateFormatter,
            confirmationRouteFactory = confirmationRouteFactory,
            confirmAccessByPassword = confirmAccessByPassword,
        ) ?: return
        actionExecutor.execute(io)
    }

    /** Leaves the group; a device that is still [active] signs its leaving with the password. */
    suspend fun onLeave(active: Boolean) {
        val io = awaitLeaveIo(
            active = active,
            texts = texts,
            useCases = useCases,
            groupId = groupId,
            confirmationRouteFactory = confirmationRouteFactory,
            confirmAccessByPassword = confirmAccessByPassword,
        ) ?: return
        actionExecutor.execute(io)
    }

    fun onAddDevice(scan: Boolean) {
        navigate(NavigationIntent.NavigateToRoute(target.addDeviceRoute(scan)))
    }

    val addDeviceActions = pairingMethodActions(::onAddDevice)

    // The order and the "added" texts depend on the devices only, not on their status.
    val devicesFlow = useCases.getKeyVaultDevices(groupId)
        .map { devices ->
            val listed = devices
                .filter { !it.revoked || it.isThisDevice }
                .sortedWith(
                    compareByDescending<DKeyVaultDevice> { it.isThisDevice }
                        .thenBy { it.label.lowercase() }
                        .thenBy { it.id },
                )
                .map { device ->
                    KeyVaultListedDevice(
                        device = device,
                        addedText = keyvaultDeviceAddedText(device, devices, dateFormatter),
                    )
                }
            devices to listed
        }
    val snapshotFlow = combine(
        devicesFlow,
        useCases.getKeyVaultSyncStatus(groupId),
    ) { (devices, listed), status ->
        KeyVaultDevicesSnapshot(
            devices = devices,
            listed = listed,
            peers = status.peers,
            relay = status.relay,
            storage = status.storage,
        )
    }
    return combine(
        snapshotFlow,
        getCanAddDevice(),
    ) { snapshot, canAddDevice ->
        val summary = keyvaultDevicesSummary(
            devices = snapshot.devices,
            peers = snapshot.peers,
            relay = snapshot.relay,
        )
        val devices = snapshot.listed
            .map { (device, addedText) ->
                val canRemove = !device.isThisDevice && !summary.removed
                keyvaultDeviceState(
                    device = device,
                    peer = snapshot.peers[device.id],
                    addedText = addedText,
                    onRemove = onClick { onRemove(device, snapshot.devices) }
                        .takeIf { canRemove },
                )
            }
        val header = keyvaultDevicesHeader(
            summary = summary,
            relay = snapshot.relay.state,
            storage = snapshot.storage,
            dateFormatter = dateFormatter,
        )
        val state = KeyVaultDevicesState(
            header = header,
            removed = summary.removed,
            removedByRemoved = summary.removedByRemoved,
            devices = devices.toPersistentList(),
            addDeviceActions = addDeviceActions
                .takeIf { canAddDevice && !summary.removed }
                ?: persistentListOf(),
            onLeave = onClick { onLeave(active = !summary.removed) },
            texts = stateTexts,
        )
        Loadable.Ok(state)
    }
}

/** Says when the [device] was added, and by which of the [devices] if it is one of them. */
private suspend fun TranslatorScope.keyvaultDeviceAddedText(
    device: DKeyVaultDevice,
    devices: List<DKeyVaultDevice>,
    dateFormatter: DateFormatter,
): String {
    val date = dateFormatter.formatDate(device.addedAt)
    val addedBy = devices
        .firstOrNull { it.id == device.addedBy }
        ?.label
    return if (addedBy != null) {
        translate(Res.string.app_link_device_added_by, date, addedBy)
    } else {
        translate(Res.string.app_link_device_added_on, date)
    }
}

/**
 * Asks to remove the [device], with the devices of [devices] it added that the user picks,
 * then for the master password: removing a device needs the authority key, which only the
 * password opens. Returns the removal, or `null` if the user stopped.
 */
// The dependencies of the dialogs.
@Suppress("LongParameterList")
private suspend fun RememberStateFlowScope.awaitRemovalIo(
    device: DKeyVaultDevice,
    devices: List<DKeyVaultDevice>,
    text: String,
    useCases: KeyVaultDevicesUseCases,
    groupId: P2pGroupId,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
    confirmAccessByPassword: ConfirmAccessByPasswordUseCase,
): IO<Unit>? {
    // A stolen device that knew the password may have added some.
    val added = devices
        .filter { it.addedBy == device.id && !it.revoked && !it.isThisDevice }
    val deviceIds = awaitRemoval(
        confirmationRouteFactory = confirmationRouteFactory,
        device = device,
        added = added,
        text = text,
        addedText = { date -> translate(Res.string.app_link_device_added_on, dateFormatter.formatDate(date)) },
    )
    val password = deviceIds?.let {
        awaitKeyVaultAuthorityPassword(
            confirmationRouteFactory = confirmationRouteFactory,
            confirmAccessByPassword = confirmAccessByPassword,
        )
    }
    return if (deviceIds != null && password != null) {
        useCases.revokeKeyVaultDevice(groupId, deviceIds, password)
    } else {
        null
    }
}

/**
 * Asks to leave the group and, while this device is [active], for the master password that
 * opens its authority key. Returns the leaving, or `null` if the user stopped.
 */
// The dependencies of the dialogs.
@Suppress("LongParameterList")
private suspend fun RememberStateFlowScope.awaitLeaveIo(
    active: Boolean,
    texts: KeyVaultDevicesTexts,
    useCases: KeyVaultDevicesUseCases,
    groupId: P2pGroupId,
    confirmationRouteFactory: ConfirmationRouteFactory,
    confirmAccessByPassword: ConfirmAccessByPasswordUseCase,
): IO<Unit>? {
    val confirmed = awaitConfirmation(
        confirmationRouteFactory = confirmationRouteFactory,
        args = ConfirmationRoute.Args(
            icon = icon(Icons.AutoMirrored.Outlined.Logout),
            title = translate(texts.leaveTitle),
            message = translate(texts.leaveConfirmText),
        ),
    ) is ConfirmationResult.Confirm
    // A device the group removed leaves without the password.
    val password = if (confirmed && active) {
        awaitKeyVaultAuthorityPassword(
            confirmationRouteFactory = confirmationRouteFactory,
            confirmAccessByPassword = confirmAccessByPassword,
        )
    } else {
        null
    }
    return when {
        !confirmed || (active && password == null) -> null
        else -> useCases.leaveKeyVaultGroup(groupId, password)
    }
}

/**
 * Asks to remove the [device], and which of the devices it [added] to remove with it.
 * Returns the ids of the devices to remove, or `null` if the user said no.
 */
private suspend fun RememberStateFlowScope.awaitRemoval(
    confirmationRouteFactory: ConfirmationRouteFactory,
    device: DKeyVaultDevice,
    added: List<DKeyVaultDevice>,
    text: String,
    addedText: suspend (Instant) -> String,
): Set<String>? {
    val note = translate(Res.string.app_link_remove_confirm_readd_note)
    val message = if (added.isEmpty()) {
        "$text\n\n$note"
    } else {
        listOf(
            text,
            note,
            translate(Res.string.app_link_remove_confirm_added_text, device.label),
        ).joinToString("\n\n")
    }
    val items = added.map { child ->
        ConfirmationRoute.Args.Item.BooleanItem(
            key = REMOVE_ADDED_KEY_PREFIX + child.id,
            title = child.label,
            text = addedText(child.addedAt),
        )
    }
    val confirmed = awaitConfirmation(
        confirmationRouteFactory = confirmationRouteFactory,
        args = ConfirmationRoute.Args(
            icon = icon(Icons.Outlined.Delete),
            title = translate(Res.string.app_link_remove_confirm_title),
            message = message,
            items = items,
        ),
    ) as? ConfirmationResult.Confirm
        ?: return null
    val also = added
        .filter { confirmed.data[REMOVE_ADDED_KEY_PREFIX + it.id] == true }
        .map { it.id }
    return setOf(device.id) + also
}

private const val REMOVE_ADDED_KEY_PREFIX = "remove_added:"

private suspend fun TranslatorScope.keyvaultDevicesHeader(
    summary: KeyVaultDevicesSummary,
    relay: DKeyVaultRelayStatus.State,
    storage: DKeyVaultRelayStorageStatus?,
    dateFormatter: DateFormatter,
): KeyVaultDevicesState.Header {
    val upToDateText = if (summary.total > 0) {
        translate(
            Res.plurals.app_link_status_devices_up_to_date_plural,
            summary.total,
            summary.upToDate,
            summary.total,
        )
    } else {
        null
    }
    return KeyVaultDevicesState.Header(
        health = keyvaultDevicesHealth(relay, summary),
        relayText = translateKeyVaultRelayStatus(relay),
        upToDate = summary.upToDate,
        total = summary.total,
        upToDateText = upToDateText,
        storageText = storage?.let { translateKeyVaultRelayStorageStatus(it, dateFormatter) },
    )
}

private suspend fun TranslatorScope.keyvaultDeviceState(
    device: DKeyVaultDevice,
    peer: DKeyVaultPeerStatus?,
    addedText: String,
    onRemove: (() -> Unit)?,
): KeyVaultDevicesState.Device {
    val dropdown = buildContextItems {
        if (onRemove != null) {
            this += FlatItemAction(
                id = "remove",
                icon = Icons.Outlined.Delete,
                title = Res.string.remove.wrap(),
                danger = true,
                onClick = onRemove,
            )
        }
    }
    // This device has no connection to itself.
    val connection = if (device.isThisDevice) {
        null
    } else {
        peer?.connection ?: DKeyVaultPeerStatus.Connection.Offline
    }
    val lastSeen = connection?.let { keyvaultDeviceLastSeen(it, peer) }
    val statusText = connection
        ?.takeIf { lastSeen == null || it == DKeyVaultPeerStatus.Connection.Connecting }
        ?.let { keyvaultDeviceStatusText(it) }
    return KeyVaultDevicesState.Device(
        id = device.id,
        label = device.label,
        platform = device.platform,
        fingerprint = device.fingerprint,
        isThisDevice = device.isThisDevice,
        addedText = addedText,
        health = connection?.let(::keyvaultDeviceHealth),
        statusText = statusText,
        lastSeen = lastSeen,
        onRemove = onRemove,
        dropdown = dropdown,
    )
}

/** When the devices last had a session, while they have none over the [connection]. */
private suspend fun TranslatorScope.keyvaultDeviceLastSeen(
    connection: DKeyVaultPeerStatus.Connection,
    peer: DKeyVaultPeerStatus?,
): KeyVaultDevicesState.LastSeen? {
    val at = peer?.lastSeenAt
    val transport = peer?.lastTransport
    if (connection is DKeyVaultPeerStatus.Connection.Connected || at == null || transport == null) {
        return null
    }
    return KeyVaultDevicesState.LastSeen(
        at = at,
        transportText = translate(transport.textRes),
    )
}

/** How the device is connected over the [connection], or that it never was. */
private suspend fun TranslatorScope.keyvaultDeviceStatusText(
    connection: DKeyVaultPeerStatus.Connection,
): String = when (connection) {
    is DKeyVaultPeerStatus.Connection.Connected -> translate(
        if (connection.upToDate) Res.string.app_link_device_connected_via else Res.string.app_link_device_behind_via,
        translate(connection.transport.textRes),
    )

    DKeyVaultPeerStatus.Connection.Connecting -> translate(Res.string.native_sync_connecting)
    DKeyVaultPeerStatus.Connection.Offline -> translate(Res.string.app_link_device_never_seen)
}
