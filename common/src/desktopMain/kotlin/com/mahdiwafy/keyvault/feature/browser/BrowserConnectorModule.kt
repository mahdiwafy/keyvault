package com.mahdiwafy.keyvault.feature.browser

import com.mahdiwafy.keyvault.common.service.browser.BrowserConnectorClient
import com.mahdiwafy.keyvault.platform.util.isRelease
import org.koin.dsl.module

/** The installer of the browser extension's connectors; only the desktop app has one. */
class BrowserConnectorModule {
    val module = module {
        single<BrowserConnectorClient> {
            // Debug builds register the connector for the development build of the extension only.
            BundledBrowserConnectorClient(dev = !isRelease)
        }
    }
}
