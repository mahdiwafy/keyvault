package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetBrowserExtensionWebSocket
import kotlinx.coroutines.flow.distinctUntilChanged

class GetBrowserExtensionWebSocketImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetBrowserExtensionWebSocket {
    private val sharedFlow = settingsReadRepository.getBrowserExtensionWebSocket()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
