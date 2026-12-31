package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.feature.p2psync.transport.Compressor
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultRoomConnector
import com.mahdiwafy.keyvault.provider.keyvault.transport.GzipCompressor
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultIceServers
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultRelayConnector
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultRelayMailboxes
import com.mahdiwafy.keyvault.provider.keyvault.transport.KtorKeyVaultRelayConnector
import com.mahdiwafy.keyvault.provider.keyvault.transport.KtorKeyVaultRelayMailboxes
import com.mahdiwafy.keyvault.provider.keyvault.transport.RelayQueueBudgets
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

/**
 * The networking of device-to-device sync that outlives a vault session. Each application
 * root binds the `KeyVaultTransportFactory`: whether it may use WebRTC is a property of
 * the app, not of `common`.
 */
internal class ApplicationKeyVaultSyncModule {
    val module = module {
        single<Compressor> {
            GzipCompressor
        }

        single<KeyVaultIceServers> {
            KeyVaultIceServers(
                httpClient = get(qualifier = named("curl")),
            )
        }

        single<KeyVaultRelayConnector> {
            KtorKeyVaultRelayConnector(
                httpClient = get(qualifier = named("curl")),
            )
        }

        single<KeyVaultRelayMailboxes> {
            KtorKeyVaultRelayMailboxes(
                httpClient = get(qualifier = named("curl")),
            )
        }

        single<KeyVaultRoomConnector>()

        // The budget of each relay's mailbox queue requests: of the process, so that locking
        // the vault does not reset what was spent, nor a relay's Retry-After.
        single<RelayQueueBudgets> {
            RelayQueueBudgets()
        }
    }
}
