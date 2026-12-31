package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.service.browser.BrowserConnectorBrowser
import kotlinx.coroutines.flow.Flow

/** The browsers whose connectors the user removed; KeyVault doesn't install them again. */
interface GetBrowserExtensionRemovedConnectors : () -> Flow<Set<BrowserConnectorBrowser>>
