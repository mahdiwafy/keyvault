package com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetCollections
import com.mahdiwafy.keyvault.common.usecase.SyncById
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountActions
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountChanges
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountPairRoute
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeOwnDevices
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeDevicesHeader
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeDevicesNowFlow
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeOwnDeviceStates
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeOwnDevices
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.nativeTokenFlow
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Id
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.provider.bitwarden.mapper.labelRes
import com.mahdiwafy.keyvault.provider.nativeaccount.host.NativeHostStatements
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeAccountPeople
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativeDevicePresence
import com.mahdiwafy.keyvault.provider.nativeaccount.people.NativePeerPresence
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.native_account_too_old
import com.mahdiwafy.keyvault.res.native_device_this_removed_text
import com.mahdiwafy.keyvault.ui.SimpleNote
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.StringResource
import org.koin.compose.currentKoinScope

@Composable
internal fun produceNativeAccountDevicesScreenState(accountId: String): Loadable<NativeAccountDevicesState> =
    with(currentKoinScope()) {
        produceNativeAccountDevicesScreenState(
            accountId = accountId,
            db = get(),
            getCollections = get(),
            people = get(),
            host = get(),
            presence = get(),
            syncById = get(),
            dateFormatter = get(),
            confirmationRouteFactory = get(),
        )
    }

@Suppress("LongParameterList") // What the screen reads the account with, and changes it with.
@Composable
internal fun produceNativeAccountDevicesScreenState(
    accountId: String,
    db: VaultDatabaseManager,
    getCollections: GetCollections,
    people: NativeAccountPeople,
    host: NativeHostStatements,
    presence: NativeDevicePresence,
    syncById: SyncById,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Loadable<NativeAccountDevicesState> = produceScreenState(
    initial = Loadable.Loading,
    key = "native_account_devices:$accountId",
    args = arrayOf(
        accountId,
        db,
        getCollections,
        people,
        host,
        presence,
        syncById,
        dateFormatter,
        confirmationRouteFactory,
    ),
) {
    val actions = NativeAccountActions(
        accountId = accountId,
        people = people,
        host = host,
        kit = null,
        discard = null,
        formatDate = dateFormatter::formatDateTime,
        confirmationRouteFactory = confirmationRouteFactory,
        presence = presence.presence(accountId),
    )
    val tokenFlow = db.nativeTokenFlow(accountId)
    nativeAccountDevicesStateProducer(
        changes = NativeAccountChanges(
            actions = actions,
            collections = getCollections().map { list -> list.filter { it.accountId == accountId } },
            syncById = syncById,
        ),
        tokenFlow = tokenFlow,
    )
}

/**
 * The device list follows the account token, people, device presence and the [changes] this device
 * makes. It stays in the loading state until the local device is available.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun RememberStateFlowScope.nativeAccountDevicesStateProducer(
    changes: NativeAccountChanges,
    tokenFlow: Flow<NativeAccountToken?>,
): Flow<Loadable<NativeAccountDevicesState>> = tokenFlow
    .distinctUntilChanged()
    .flatMapLatest { token ->
        if (token == null) return@flatMapLatest flowOf(Loadable.Loading)
        combine(nativeDevicesNowFlow(changes.actions), changes.state) { now, change ->
            val own = nativeOwnDevices(token, now.people, now.thisDevice)
                ?: return@combine Loadable.Loading
            Loadable.Ok(nativeAccountDevicesState(changes, change, own, now.presence, token.type.labelRes))
        }
    }

private suspend fun RememberStateFlowScope.nativeAccountDevicesState(
    changes: NativeAccountChanges,
    change: NativeAccountChanges.State,
    own: NativeOwnDevices,
    presence: Map<Id, NativePeerPresence>,
    vaultLabel: StringResource,
): NativeAccountDevicesState {
    val states = nativeOwnDeviceStates(changes, change, own, presence)
    return NativeAccountDevicesState(
        thisDevice = states.thisDevice,
        peers = states.others.toPersistentList(),
        removed = states.removed.toPersistentList(),
        header = nativeDevicesHeader(states.others),
        notes = nativeDevicesNotes(own),
        onAddDevice = if (own.signs) {
            {
                // A click from the previous frame can arrive after a removal starts.
                if (!changes.state.value.busy) openNativePairing(changes.actions.accountId)
            }
        } else {
            null
        },
        onRemoveThis = states.onRemoveThis,
        busy = change.busy,
        vaultLabel = vaultLabel,
    )
}

/** Opens the pairing by which this device shows a code that adds the account [accountId] to another one. */
internal fun RememberStateFlowScope.openNativePairing(accountId: String) {
    val route = NativeAccountPairRoute(accountId)
    navigate(NavigationIntent.NavigateToRoute(route))
}

/** Why this device changes nothing: its version of the app is too old, or it was removed. */
private suspend fun RememberStateFlowScope.nativeDevicesNotes(own: NativeOwnDevices): ImmutableList<SimpleNote> =
    buildList {
        if (own.tooOld) {
            this += SimpleNote(translate(Res.string.native_account_too_old), SimpleNote.Type.ERROR)
        }
        if (own.stopped) {
            this += SimpleNote(translate(Res.string.native_device_this_removed_text), SimpleNote.Type.ERROR)
        }
    }.toPersistentList()
