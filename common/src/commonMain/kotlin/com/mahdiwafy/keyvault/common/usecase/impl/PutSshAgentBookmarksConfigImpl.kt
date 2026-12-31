package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentBookmarksConfig

class PutSshAgentBookmarksConfigImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutSshAgentBookmarksConfig {
    override fun invoke(enabled: Boolean): IO<Unit> = settingsReadWriteRepository
        .setSshAgentBookmarksConfig(enabled)
}
