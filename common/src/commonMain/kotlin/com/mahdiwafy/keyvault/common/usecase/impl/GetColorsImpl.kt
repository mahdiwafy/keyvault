package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AppColors
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetColors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class GetColorsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetColors {
    private val sharedFlow = settingsReadRepository.getColors()
        .distinctUntilChanged()

    override fun invoke(): Flow<AppColors?> = sharedFlow
}
