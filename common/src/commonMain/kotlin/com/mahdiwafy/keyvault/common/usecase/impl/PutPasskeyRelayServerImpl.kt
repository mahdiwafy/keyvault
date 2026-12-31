package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.PasskeyRelayServer
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutPasskeyRelayServer

class PutPasskeyRelayServerImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutPasskeyRelayServer {
    override fun invoke(server: PasskeyRelayServer): IO<Unit> = settingsReadWriteRepository
        .setPasskeyRelayServer(server)
}
