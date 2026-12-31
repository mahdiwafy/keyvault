package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.GpgAgentFilter
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgAgentFilter

class PutGpgAgentFilterImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgAgentFilter {
    override fun invoke(filter: GpgAgentFilter): IO<Unit> = settingsReadWriteRepository
        .setGpgAgentFilter(filter.normalize())
}
