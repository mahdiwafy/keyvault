package com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices.NativeDeviceDetailsState.Row
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeDeviceName
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeShownNames
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.shortId
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.status
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.feature.nativeaccount.account.AccountFormats
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.nativeaccount.pair.SessionProfiles
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.provider.keyvault.keyvaultPlatformName
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeAccountPeople
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeDevicePresence
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeDeviceRecord
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativePeers
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSyncSnapshot
import com.mahdiwafy.keyvault.provider.nativeaccount.sync.NativeSyncStatus
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_device_name_default_android
import com.mahdiwafy.keyvault.res.app_link_device_name_default_desktop
import com.mahdiwafy.keyvault.res.app_link_device_name_default_ios
import com.mahdiwafy.keyvault.res.app_link_device_name_default_macos
import com.mahdiwafy.keyvault.res.app_link_device_name_default_wear
import com.mahdiwafy.keyvault.res.app_link_device_never_seen
import com.mahdiwafy.keyvault.res.app_link_this_device
import com.mahdiwafy.keyvault.res.generic_detail_pair
import com.mahdiwafy.keyvault.res.generic_list_separator
import com.mahdiwafy.keyvault.res.native_device_connected
import com.mahdiwafy.keyvault.res.native_device_first_seen
import com.mahdiwafy.keyvault.res.native_device_formats
import com.mahdiwafy.keyvault.res.native_device_last_contact
import com.mahdiwafy.keyvault.res.native_device_profile_floor
import com.mahdiwafy.keyvault.res.native_device_profiles
import com.mahdiwafy.keyvault.res.native_device_removal_received
import com.mahdiwafy.keyvault.res.native_device_reported_at
import com.mahdiwafy.keyvault.res.native_people_you
import com.mahdiwafy.keyvault.res.native_sync_changes_plural
import com.mahdiwafy.keyvault.res.native_sync_nothing_waiting
import com.mahdiwafy.keyvault.res.native_sync_oldest
import com.mahdiwafy.keyvault.res.native_sync_sending_section_title
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import org.koin.compose.currentKoinScope
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
internal fun produceNativeDeviceDetailsState(
    accountId: String,
    device: Id,
): NativeDeviceDetailsState = with(currentKoinScope()) {
    val people = get<NativeAccountPeople>()
    val presence = get<NativeDevicePresence>()
    val sync = get<NativeSyncStatus>()
    val dates = get<DateFormatter>()
    produceScreenState<NativeDeviceDetailsState>(
        initial = NativeDeviceDetailsState.Loading,
        key = "native_device_details:$accountId:$device",
        args = arrayOf(accountId, device, people, presence, sync, dates),
    ) {
        val retry = MutableStateFlow(0)
        retry.flatMapLatest {
            people.deviceRecord(accountId, device).flatMapLatest { record ->
                when {
                    record == null -> flowOf(NativeDeviceDetailsState.Unavailable)

                    device == record.local.id -> {
                        val local = NativePeers.Capabilities(
                            formats = AccountFormats.Current.readable,
                            profiles = SessionProfiles.Current.allowed,
                        )
                        flowOf(nativeDeviceDetailsState(record, NativeSyncSnapshot(), local, dates))
                    }

                    else -> combine(
                        sync.status(accountId),
                        presence.capabilities(accountId, record.local.id, device),
                    ) { snapshot, capabilities ->
                        nativeDeviceDetailsState(record, snapshot, capabilities, dates)
                    }
                }
            }.onStart { emit(NativeDeviceDetailsState.Loading) }
                .catch { emit(NativeDeviceDetailsState.Failed { retry.update { it + 1 } }) }
        }.flowOn(Dispatchers.Default)
    }
}

internal suspend fun RememberStateFlowScope.nativeDeviceDetailsState(
    record: NativeDeviceRecord,
    snapshot: NativeSyncSnapshot,
    capabilities: NativePeers.Capabilities,
    dates: DateFormatter,
): NativeDeviceDetailsState.Content {
    val device = record.device
    val names = nativeShownNames(record.people, includeRemoved = true)
    val own = record.people.firstOrNull { it.isOwn }?.id
    val you = translate(Res.string.native_people_you)
    fun name(id: Id) = if (id == own) you else names[id] ?: shortId(id)
    val platform = device.platform ?: if (record.isLocal) CurrentPlatform.keyvaultPlatformName() else ""
    val person = name(record.person.id)
    val status = when {
        !device.active -> translate(device.removal.status)
        record.isLocal -> translate(Res.string.app_link_this_device)
        record.connected(snapshot) -> translate(Res.string.native_device_connected)
        else -> null
    }
    val id = device.id.toString()
    val copy = copier()
    return NativeDeviceDetailsState.Content(
        name = nativeDeviceName(device.label, device.id),
        platform = platform,
        subtitle = if (platform.isBlank()) {
            person
        } else {
            translate(Res.string.generic_detail_pair, person, platformName(platform))
        },
        status = status,
        health = when {
            !device.active -> KeyVaultDevicesState.Health.WARNING
            record.connected(snapshot) -> KeyVaultDevicesState.Health.OK
            else -> KeyVaultDevicesState.Health.NEUTRAL
        },
        id = id,
        copyId = { copy.copy(id, hidden = false, type = CopyText.Type.ID) },
        history = historyRows(record, snapshot, dates, ::name),
        compatibility = compatibilityRows(capabilities, dates),
    )
}

private val NativeDeviceRecord.isLocal: Boolean get() = device.id == local.id

private val NativeDeviceRecord.syncs: Boolean
    get() = !isLocal && device.active && person.active && !local.stopped && !local.belowMinimum

private fun NativeDeviceRecord.connected(snapshot: NativeSyncSnapshot): Boolean =
    syncs && snapshot.presence[device.id]?.connected == true

private suspend fun RememberStateFlowScope.historyRows(
    record: NativeDeviceRecord,
    snapshot: NativeSyncSnapshot,
    dates: DateFormatter,
    name: (Id) -> String,
): List<Row> = buildList {
    record.firstSeen?.let { add(Row(Res.string.native_device_first_seen, dates.formatDateTime(it))) }
    if (!record.isLocal) {
        val lastMet = snapshot.presence[record.device.id]?.lastMet
        contactRow(lastMet, record.connected(snapshot), dates)?.let(::add)
    }
    record.removal?.let {
        val value = translate(Res.string.generic_detail_pair, name(it.by), dates.formatDateTime(it.at))
        add(Row(Res.string.native_device_removal_received, value))
    }
    if (record.syncs) add(waitingRow(snapshot, record.device.id, dates))
}

private suspend fun RememberStateFlowScope.contactRow(
    lastMet: Instant?,
    connected: Boolean,
    dates: DateFormatter,
): Row? {
    if (connected && lastMet == null) return null
    val value = lastMet?.let(dates::formatDateTime) ?: translate(Res.string.app_link_device_never_seen)
    return Row(Res.string.native_device_last_contact, value)
}

private suspend fun RememberStateFlowScope.waitingRow(
    snapshot: NativeSyncSnapshot,
    device: Id,
    dates: DateFormatter,
): Row {
    val wait = snapshot.outbox.firstOrNull { it.device == device && it.count > 0 }
        ?: return Row(Res.string.native_sync_sending_section_title, translate(Res.string.native_sync_nothing_waiting))
    return Row(
        title = Res.string.native_sync_sending_section_title,
        value = translate(Res.string.native_sync_oldest, dates.formatDateTime(wait.oldest)),
        count = translate(Res.plurals.native_sync_changes_plural, wait.count, wait.count),
    )
}

private suspend fun RememberStateFlowScope.platformName(platform: String): String = when (platform) {
    "android" -> translate(Res.string.app_link_device_name_default_android)
    "wear" -> translate(Res.string.app_link_device_name_default_wear)
    "ios" -> translate(Res.string.app_link_device_name_default_ios)
    "macos" -> translate(Res.string.app_link_device_name_default_macos)
    "desktop" -> translate(Res.string.app_link_device_name_default_desktop)
    "linux", "windows" -> platform.replaceFirstChar { it.uppercaseChar() }
    else -> platform
}

private suspend fun RememberStateFlowScope.compatibilityRows(
    capabilities: NativePeers.Capabilities,
    dates: DateFormatter,
): List<Row> = buildList {
    val separator = translate(Res.string.generic_list_separator)
    if (capabilities.formats.isNotEmpty()) {
        add(Row(Res.string.native_device_formats, capabilities.formats.joinToString(separator)))
    }
    capabilities.profiles?.let { add(Row(Res.string.native_device_profiles, it.joinToString(separator))) }
    capabilities.floor?.takeIf { it > 0 }?.let { add(Row(Res.string.native_device_profile_floor, it.toString())) }
    capabilities.observedAt?.let {
        add(Row(Res.string.native_device_reported_at, dates.formatDateTime(Instant.fromEpochMilliseconds(it))))
    }
}
