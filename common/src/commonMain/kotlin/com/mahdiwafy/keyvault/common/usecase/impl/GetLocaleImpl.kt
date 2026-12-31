package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetLocale
import kotlinx.coroutines.flow.Flow

class GetLocaleImpl(
    private val settingsReadRepository: SettingsReadRepository,
) : GetLocale {
    override fun invoke(): Flow<String?> = settingsReadRepository
        .getLocale()
}
