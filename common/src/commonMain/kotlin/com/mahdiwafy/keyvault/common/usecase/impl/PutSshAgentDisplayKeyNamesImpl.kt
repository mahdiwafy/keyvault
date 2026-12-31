package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentPublicKeyRepository
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentDisplayKeyNames

class PutSshAgentDisplayKeyNamesImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
    private val sshAgentPublicKeyRepository: SshAgentPublicKeyRepository,
) : PutSshAgentDisplayKeyNames {
    override fun invoke(displayKeyNames: Boolean): IO<Unit> = {
        settingsReadWriteRepository
            .setSshAgentDisplayKeyNames(displayKeyNames)
            .invoke()
        if (!displayKeyNames) {
            sshAgentPublicKeyRepository.clearNames()
                .invoke()
        }
    }
}
