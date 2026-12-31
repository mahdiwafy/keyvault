package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionWebSocket

class PutBrowserExtensionWebSocketImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutBrowserExtensionWebSocket {
    override fun invoke(enabled: Boolean): IO<Unit> = settingsReadWriteRepository
        .setBrowserExtensionWebSocket(enabled)
}
