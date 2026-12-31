package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverAutoRefresh

class PutGpgKeyserverAutoRefreshImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutGpgKeyserverAutoRefresh {
    override fun invoke(autoRefresh: Boolean) = settingsReadWriteRepository
        .setGpgKeyserverAutoRefresh(autoRefresh)
}
