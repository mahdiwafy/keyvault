package com.mahdiwafy.keyvault.provider.keyvault.applink

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.handleError
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.DAppLinkState
import com.mahdiwafy.keyvault.common.model.DAppLinkSyncCategory
import com.mahdiwafy.keyvault.common.model.DAppLinkThisDevice
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkState
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkSyncCategories
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkThisDevice
import com.mahdiwafy.keyvault.common.usecase.GetDefaultDeviceLabel
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkDeviceLabel
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkNetwork
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkSyncCategory
import com.mahdiwafy.keyvault.common.usecase.PutKeyVaultDeviceLabel
import com.mahdiwafy.keyvault.common.usecase.PutKeyVaultNetworkSettings
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork
import com.mahdiwafy.keyvault.feature.p2psync.model.DeviceRecordRules
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.requireValidDeviceLabel
import com.mahdiwafy.keyvault.provider.keyvault.P2pMembershipStore
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionLauncher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

class GetAppLinkStateImpl(
    private val service: AppLinkService,
) : GetAppLinkState {
    override fun invoke(): Flow<DAppLinkState> = service.observeState()
}

class GetAppLinkSyncCategoriesImpl(
    private val switches: AppSyncSwitches,
) : GetAppLinkSyncCategories {
    override fun invoke(): Flow<Map<DAppLinkSyncCategory, Boolean>> = switches.enabled()
}

/**
 * Saves the switch and queues a sync pass. A category turned on asks the peers for their
 * state again over the [sessions] that run: this device dropped their entries of it while
 * it was off, see [AppLinkSyncPass].
 */
class PutAppLinkSyncCategoryImpl(
    private val switches: AppSyncSwitches,
    private val queueSync: () -> IO<Unit>,
    private val sessions: () -> KeyVaultSessionLauncher,
) : PutAppLinkSyncCategory {
    override fun invoke(
        category: DAppLinkSyncCategory,
        enabled: Boolean,
    ): IO<Unit> = switches
        .set(category, enabled)
        .effectTap {
            if (enabled) sessions().requestResend(P2pGroupId.APP_LINK_ID)
        }
        .flatMap { queueSync() }
}

/** The membership of the link wins while there is one; then the saved settings. */
class GetAppLinkThisDeviceImpl(
    private val membershipStore: P2pMembershipStore,
    private val settings: AppLinkDeviceSettings,
    private val getDefaultDeviceLabel: GetDefaultDeviceLabel,
) : GetAppLinkThisDevice {
    override fun invoke(): Flow<DAppLinkThisDevice> {
        // Only a suggestion: the user renames the device.
        val defaultLabelFlow = flow {
            val label = getDefaultDeviceLabel()
                .handleError { "" }
                .bind()
            emit(label)
        }
        return combine(
            membershipStore.observe(P2pGroupId.AppLink),
            settings.label(),
            settings.network(),
            defaultLabelFlow,
        ) { membership, label, network, defaultLabel ->
            DAppLinkThisDevice(
                label = membership?.device?.label
                    ?: label
                    ?: defaultLabel,
                network = membership?.network
                    ?: network,
            )
        }.distinctUntilChanged()
    }
}

/**
 * Saves the name for the next link, and renames this device in the link if there is one.
 * The name, trimmed, must be valid, see [DeviceRecordRules.isValidLabel].
 */
class PutAppLinkDeviceLabelImpl(
    private val membershipStore: P2pMembershipStore,
    private val settings: AppLinkDeviceSettings,
    private val putKeyVaultDeviceLabel: PutKeyVaultDeviceLabel,
) : PutAppLinkDeviceLabel {
    override fun invoke(
        label: String,
    ): IO<Unit> = ioEffect {
        val newLabel = requireValidDeviceLabel(label)
        settings.setLabel(newLabel).bind()
        if (membershipStore.get(P2pGroupId.AppLink) != null) {
            putKeyVaultDeviceLabel(P2pGroupId.AppLink, newLabel).bind()
        }
    }
}

/** Saves the settings for the next link, and changes them in the link if there is one. */
class PutAppLinkNetworkImpl(
    private val service: AppLinkService,
    private val settings: AppLinkDeviceSettings,
    private val putKeyVaultNetworkSettings: PutKeyVaultNetworkSettings,
) : PutAppLinkNetwork {
    override fun invoke(
        network: P2pNetwork,
    ): IO<Unit> = ioEffect {
        // Each store normalizes the settings.
        settings.setNetwork(network).bind()
        if (service.membership() != null) {
            putKeyVaultNetworkSettings(P2pGroupId.AppLink, network).bind()
            if (!network.relayStorage) service.discardDownload()
        }
    }
}
