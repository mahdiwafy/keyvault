package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.SshAgentFilter
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutSshAgentFilter

class PutSshAgentFilterImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutSshAgentFilter {
    override fun invoke(filter: SshAgentFilter): IO<Unit> = settingsReadWriteRepository
        .setSshAgentFilter(filter.normalize())
}

