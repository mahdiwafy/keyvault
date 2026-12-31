package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgent

class PutGpgAgentImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgAgent {
    override fun invoke(gpgAgent: Boolean): IO<Unit> = settingsReadWriteRepository
        .setGpgAgent(gpgAgent)
}
