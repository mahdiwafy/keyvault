package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.PasskeyRelayServer
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetPasskeyRelayServer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class GetPasskeyRelayServerImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetPasskeyRelayServer {
    private val sharedFlow = settingsReadRepository.getPasskeyRelayServer()
        .map { it ?: PasskeyRelayServer.Google }
        .distinctUntilChanged()

    override fun invoke(): Flow<PasskeyRelayServer> = sharedFlow
}
