package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AppTheme
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class GetThemeImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetTheme {
    private val sharedFlow = settingsReadRepository.getTheme()
        .distinctUntilChanged()

    override fun invoke(): Flow<AppTheme?> = sharedFlow
}
