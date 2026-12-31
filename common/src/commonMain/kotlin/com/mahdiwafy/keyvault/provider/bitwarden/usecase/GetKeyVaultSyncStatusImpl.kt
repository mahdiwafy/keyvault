package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.model.DKeyVaultPeerStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultRelayStatus
import com.mahdiwafy.keyvault.common.model.DKeyVaultSyncStatus
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.GetKeyVaultSyncStatus
import com.mahdiwafy.keyvault.common.util.sqldelight.flatMapQueryToList
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionRegistry
import com.mahdiwafy.keyvault.provider.keyvault.session.keyvaultTransportOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.time.Instant

class GetKeyVaultSyncStatusImpl(
    private val db: VaultDatabaseManager,
    private val registry: KeyVaultSessionRegistry,
) : GetKeyVaultSyncStatus {
    override fun invoke(
        groupId: P2pGroupId,
    ): Flow<DKeyVaultSyncStatus> {
        val rowsFlow = db
            .get()
            .effectMap { database ->
                database.p2pPeerStateQueries.getByGroupId(groupId = groupId.id)
            }
            .flatMapQueryToList(Dispatchers.Default)
        return combine(
            registry.status(groupId.id),
            rowsFlow,
        ) { status, rows ->
            val rowsById = rows.associateBy { it.deviceId }
            // Without a live session every peer is offline.
            val connections = status?.peers.orEmpty()
            val peers = (connections.keys + rowsById.keys).associateWith { deviceId ->
                val row = rowsById[deviceId]
                DKeyVaultPeerStatus(
                    deviceId = deviceId,
                    connection = connections[deviceId] ?: DKeyVaultPeerStatus.Connection.Offline,
                    lastSeenAt = row?.lastSeenAt?.let(Instant::fromEpochMilliseconds),
                    lastTransport = row?.lastTransport?.let(::keyvaultTransportOf),
                )
            }
            DKeyVaultSyncStatus(
                relay = DKeyVaultRelayStatus(
                    state = status?.relay ?: DKeyVaultRelayStatus.State.OFFLINE,
                    revoked = status?.revoked == true,
                ),
                peers = peers,
                tooLarge = status?.tooLarge,
                storage = status?.storage,
            )
        }.distinctUntilChanged()
    }
}
