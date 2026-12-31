package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.browser.BrowserConnectorBrowser
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionRemovedConnectors

class PutBrowserExtensionRemovedConnectorsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutBrowserExtensionRemovedConnectors {
    override fun invoke(browsers: Set<BrowserConnectorBrowser>): IO<Unit> = settingsReadWriteRepository
        .setBrowserExtensionRemovedConnectors(browsers.mapTo(mutableSetOf()) { it.id })
}
