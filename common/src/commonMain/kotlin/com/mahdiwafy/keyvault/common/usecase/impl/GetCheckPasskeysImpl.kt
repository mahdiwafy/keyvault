package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCheckPasskeys
import kotlinx.coroutines.flow.distinctUntilChanged

class GetCheckPasskeysImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCheckPasskeys {
    private val sharedFlow = settingsReadRepository.getCheckPasskeys()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
