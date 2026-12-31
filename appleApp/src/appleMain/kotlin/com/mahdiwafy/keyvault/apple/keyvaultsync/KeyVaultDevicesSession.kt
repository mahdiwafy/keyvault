package com.mahdiwafy.keyvault.apple.keyvaultsync

import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.apple.core.newHeadlessStateFlowScope
import com.mahdiwafy.keyvault.apple.core.sessionKoin
import com.mahdiwafy.keyvault.apple.throttleLatest
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.applink.appLinkDevicesStateProducer
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.keyvaultDevicesUseCases
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import org.koin.core.scope.Scope

/**
 * The devices of one sync group, such as the linked apps, driven by the
 * shared Compose producer. Removing and leaving ask first, through the dialog
 * bridge; Swift opens the pairing screen itself. Main-confined.
 */
class KeyVaultDevicesSession internal constructor(
    private val ctx: CoreContext,
    private val target: Target,
) {
    /** The sync group of the screen. */
    internal sealed interface Target {
        /** The linked apps. */
        data object AppLink : Target
    }

    internal var navigationInterceptorProvider: ((Scope) -> ((NavigationIntent) -> Boolean))? = null

    private val session = DetailSession<KeyVaultDevicesSnapshot, KeyVaultDevicesActions>()

    /** Emits [KeyVaultDevicesSnapshot.empty] while the vault is locked. */
    fun observe(
        onChange: (KeyVaultDevicesSnapshot) -> Unit,
    ): KeyVaultCancellable = session.observe(onChange) { publish ->
        ctx.launchSessionObserver(
            onLocked = { publish(KeyVaultDevicesSnapshot.empty, KeyVaultDevicesActions(null)) },
        ) { state ->
            val sessionKoin = state.sessionKoin
            val screen = ctx.koin
                .newHeadlessStateFlowScope(
                    "keyvault_devices",
                    this,
                    navigationInterceptorProvider?.invoke(sessionKoin),
                )
            val producerFlow = when (target) {
                Target.AppLink -> screen.appLinkDevicesStateProducer(
                    useCases = sessionKoin.keyvaultDevicesUseCases(),
                    dateFormatter = sessionKoin.get(),
                    confirmationRouteFactory = sessionKoin.get(),
                    confirmAccessByPassword = sessionKoin.get(),
                    getPurchased = sessionKoin.get(),
                    getAppLinkThisDevice = sessionKoin.get(),
                )
            }
            producerFlow
                .mapNotNull { it.getOrNull() }
                .throttleLatest()
                .map { input ->
                    buildSnapshot(input) to KeyVaultDevicesActions(input)
                }
                .collectOnMain { (snapshot, actions) -> publish(snapshot, actions) }
        }
    }

    fun close() = session.close()

    private fun buildSnapshot(
        state: KeyVaultDevicesState,
    ): KeyVaultDevicesSnapshot {
        val header = state.header
        return KeyVaultDevicesSnapshot(
            loaded = true,
            header = KeyVaultDevicesSnapshot.Header(
                status = header.health.toStatus(),
                // The linked apps always have one.
                relayText = header.relayText.orEmpty(),
                upToDate = header.upToDate,
                total = header.total,
                upToDateText = header.upToDateText,
                storageText = header.storageText,
            ),
            removed = state.removed,
            removedByRemoved = state.removedByRemoved,
            devices = state.devices.map { device -> device.toSnapshot() },
            canAddDevice = state.addDeviceActions.isNotEmpty(),
            addDeviceTitle = state.texts.addDeviceTitle,
            canLeave = state.onLeave != null,
            leaveTitle = state.texts.leaveTitle,
            leaveText = state.texts.leaveText,
        )
    }

    /** The screen's callbacks, published atomically with the snapshot built from the same [state]. */
    private class KeyVaultDevicesActions(val state: KeyVaultDevicesState?) {
        fun device(id: String) = state?.devices?.firstOrNull { it.id == id }
    }

    /** Asks, then removes the device [id] from the sync group. */
    fun remove(id: String) = session.withActions { it.device(id)?.onRemove?.invoke() }

    /** Asks, then takes this device out of the sync group. */
    fun leave() = session.withActions { it.state?.onLeave?.invoke() }
}

private fun KeyVaultDevicesState.Device.toSnapshot() = KeyVaultDevicesSnapshot.Device(
    id = id,
    label = label,
    platform = platform,
    // The linked apps always have both.
    fingerprint = fingerprint.orEmpty(),
    isThisDevice = isThisDevice,
    addedText = addedText.orEmpty(),
    status = health?.toStatus(),
    statusText = statusText,
    // Swift formats the time since the last session, so it stays current.
    lastSeenAtMs = lastSeen?.at?.toEpochMilliseconds(),
    lastTransportText = lastSeen?.transportText,
    canRemove = onRemove != null,
)

private fun KeyVaultDevicesState.Health.toStatus(): KeyVaultDevicesSnapshot.Status = when (this) {
    KeyVaultDevicesState.Health.ERROR -> KeyVaultDevicesSnapshot.Status.ERROR
    KeyVaultDevicesState.Health.OK -> KeyVaultDevicesSnapshot.Status.OK
    KeyVaultDevicesState.Health.NEUTRAL -> KeyVaultDevicesSnapshot.Status.NEUTRAL
    KeyVaultDevicesState.Health.WARNING -> KeyVaultDevicesSnapshot.Status.WARNING
}
