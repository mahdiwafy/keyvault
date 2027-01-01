package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultTransportFactory
import org.koin.dsl.module

/** How the native Apple apps reach the other devices of a sync group. */
internal class AppleKeyVaultSyncModule {
    val module = module {
        single<KeyVaultTransportFactory> { KeyVaultTransportFactory.RelayOnly }
    }
}
