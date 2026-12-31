package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetCachePremium
import kotlinx.coroutines.flow.distinctUntilChanged

class GetCachePremiumImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetCachePremium {
    private val sharedFlow = settingsReadRepository
        .getCachePremium()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
