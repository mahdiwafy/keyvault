package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetThemeUseAmoledDark
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class GetThemeUseAmoledDarkImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetThemeUseAmoledDark {
    private val sharedFlow = settingsReadRepository.getThemeUseAmoledDark()
        .distinctUntilChanged()

    override fun invoke(): Flow<Boolean> = sharedFlow
}
