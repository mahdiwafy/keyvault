package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.PutKeyVaultDeviceLabel
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pMembership
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.feature.p2psync.crypto.P2pCrypto
import com.mahdiwafy.keyvault.feature.p2psync.model.DeviceRecordRules
import com.mahdiwafy.keyvault.provider.keyvault.P2pMembershipStore
import com.mahdiwafy.keyvault.provider.keyvault.QueueP2pSync
import com.mahdiwafy.keyvault.provider.keyvault.sync.KeyVaultSyncStore
import kotlinx.coroutines.Dispatchers
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Renames this device. The name goes into the sync group membership and,
 * while the device is active, into its roster record, which the device signs again with
 * a newer update stamp. A sync then hands the record to the other devices.
 *
 * The name, trimmed, must be valid by the rules every device checks, see
 * [DeviceRecordRules.isValidLabel]: the other devices drop a record with another one.
 */
class PutKeyVaultDeviceLabelImpl(
    private val db: VaultDatabaseManager,
    private val membershipStore: P2pMembershipStore,
    private val crypto: P2pCrypto,
    private val queueSync: QueueP2pSync,
    private val windowCoroutineScope: WindowCoroutineScope,
    private val now: () -> Instant = { Clock.System.now() },
) : PutKeyVaultDeviceLabel {
    companion object {
        private const val TAG = "PutKeyVaultDeviceLabel"
    }

    override fun invoke(
        groupId: P2pGroupId,
        label: String,
    ): IO<Unit> = ioEffect(Dispatchers.Default) {
        val newLabel = requireValidDeviceLabel(label)
        val renamed = db
            .mutate(TAG) { database ->
                val membership = membershipStore.update(database, groupId) { membership ->
                    membership.copy(
                        device = membership.device.copy(label = newLabel),
                    )
                }
                database.renameRosterRecord(groupId.id, membership, newLabel)
            }
            .bind()
        // Tell the other devices.
        if (renamed) {
            queueSync(groupId)
                .launchIn(windowCoroutineScope)
        }
    }

    /**
     * Signs the roster record of this device again with [label]. Returns `false` if the
     * record has that name already, or the device is not active in the group.
     */
    private fun Database.renameRosterRecord(
        groupId: String,
        membership: P2pMembership,
        label: String,
    ): Boolean = KeyVaultSyncStore(this, groupId)
        .loadValidated(membership, crypto)
        .updateSelf(now, label = label)
}

/**
 * Returns the [label] trimmed.
 *
 * @throws IllegalArgumentException if it is not a valid name of a device, see
 *   [DeviceRecordRules.isValidLabel].
 */
internal fun requireValidDeviceLabel(label: String): String {
    val trimmed = label.trim()
    require(DeviceRecordRules.isValidLabel(trimmed)) {
        "The name of a device must be 1 to ${DeviceRecordRules.MAX_LABEL_LENGTH} characters, " +
            "without control characters."
    }
    return trimmed
}
