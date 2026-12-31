package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeyRepository
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentDisplayKeyNames

class PutGpgAgentDisplayKeyNamesImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
    private val gpgPublicKeyRepository: GpgPublicKeyRepository,
) : PutGpgAgentDisplayKeyNames {
    override fun invoke(displayKeyNames: Boolean): IO<Unit> = {
        settingsReadWriteRepository
            .setGpgAgentDisplayKeyNames(displayKeyNames)
            .bind()
        if (!displayKeyNames) {
            gpgPublicKeyRepository.clearNames()
                .bind()
        }
    }
}
