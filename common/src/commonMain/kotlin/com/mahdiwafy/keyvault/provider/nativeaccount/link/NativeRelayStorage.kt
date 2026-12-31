package com.mahdiwafy.keyvault.provider.nativeaccount.link

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork
import com.mahdiwafy.keyvault.core.store.bitwarden.normalized
import com.mahdiwafy.keyvault.provider.keyvault.isSelfHostedRelay
import com.mahdiwafy.keyvault.provider.keyvault.transport.RelayEndpoint
import com.mahdiwafy.keyvault.provider.nativeaccount.nativeAccountToken
import com.mahdiwafy.keyvault.provider.nativeaccount.store.NativeOutbox

/** The relay and its credentials are local to one vault on one device. */
class NativeRelayStorage(private val db: VaultDatabaseManager) {
    private companion object {
        const val TAG = "NativeRelayStorage"
    }

    suspend fun set(
        accountId: String,
        network: P2pNetwork,
    ): Boolean {
        val settings = network.normalized()
        return update(accountId) { token ->
            val changed = token.copy(
                relayUrl = settings.relayUrl,
                iceUrl = settings.iceUrl,
                relayAccessToken = settings.accessToken,
                relayStorage = settings.relayStorage,
            )
            val endpoint = changed.relayEndpoint() ?: return@update null
            changed.takeIf { settings.accessToken == null || endpoint.supportsAccessToken }
        }
    }

    suspend fun set(
        accountId: String,
        on: Boolean,
    ): Boolean = update(accountId) { it.copy(relayStorage = on) }

    private suspend fun update(
        accountId: String,
        change: (NativeAccountToken) -> NativeAccountToken?,
    ): Boolean = db.mutate(TAG) { database ->
        database.transactionWithResult {
            val token = database.nativeAccountToken(accountId) ?: return@transactionWithResult false
            val next = change(token) ?: return@transactionWithResult false
            if (next != token) {
                database.accountQueries.insert(accountId = token.id, data = next)
                // Never leave queued items after turning storage off. Items on the old relay expire there.
                if (!next.relayStorage) NativeOutbox(database, accountId).clear()
            }
            true
        }
    }.bind()
}

internal fun NativeAccountToken.relayNetwork() = P2pNetwork(
    relayUrl = relayUrl,
    iceUrl = iceUrl,
    accessToken = relayAccessToken,
    relayStorage = relayStorage,
)

/** A scanned code may name an arbitrary relay. Only offer credentials over TLS. */
internal val RelayEndpoint.supportsAccessToken: Boolean
    get() = webSocketUrl.startsWith("wss://") &&
        '@' !in webSocketUrl.substringAfter("://").substringBefore('/') &&
        isSelfHostedRelay(webSocketUrl)
