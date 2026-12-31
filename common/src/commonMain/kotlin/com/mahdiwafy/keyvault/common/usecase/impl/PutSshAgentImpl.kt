package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutSshAgent

class PutSshAgentImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutSshAgent {
    override fun invoke(sshAgent: Boolean): IO<Unit> = settingsReadWriteRepository
        .setSshAgent(sshAgent)
}
