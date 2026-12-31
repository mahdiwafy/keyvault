package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetVersionLog
import kotlinx.coroutines.flow.distinctUntilChanged

class GetVersionLogImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetVersionLog {
    private val sharedFlow = settingsReadRepository.getAppVersionLog()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
