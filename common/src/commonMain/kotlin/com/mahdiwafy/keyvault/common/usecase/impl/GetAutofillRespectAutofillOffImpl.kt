package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillRespectAutofillOff
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillRespectAutofillOffImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutofillRespectAutofillOff {
    private val sharedFlow = settingsReadRepository.getAutofillRespectAutofillOff()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
