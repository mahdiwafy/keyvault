package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.browser.BrowserConnectorBrowser

interface PutBrowserExtensionRemovedConnectors : (Set<BrowserConnectorBrowser>) -> IO<Unit>
