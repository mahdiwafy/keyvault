package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.feature.p2pwebrtc.WebRtcTransportFactory
import com.mahdiwafy.keyvault.platform.AppleSessionMode
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultTransportFactory
import org.koin.dsl.module

/** How the native Apple apps reach the other devices of a sync group. */
internal class AppleKeyVaultSyncModule {
    val module = module {
        single<KeyVaultTransportFactory> {
            // The AutoFill extension is short-lived and never starts WebRTC.
            if (getOrNull<AppleSessionMode>() == AppleSessionMode.AUTOFILL) {
                KeyVaultTransportFactory.RelayOnly
            } else {
                KeyVaultTransportFactory.preferring(WebRtcTransportFactory())
            }
        }
    }
}
