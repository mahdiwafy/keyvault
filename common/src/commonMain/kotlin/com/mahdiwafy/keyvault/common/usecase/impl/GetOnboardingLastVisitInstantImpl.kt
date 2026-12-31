package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetOnboardingLastVisitInstant
import kotlinx.coroutines.flow.distinctUntilChanged

class GetOnboardingLastVisitInstantImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetOnboardingLastVisitInstant {
    private val sharedFlow = settingsReadRepository.getOnboardingLastVisitInstant()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
