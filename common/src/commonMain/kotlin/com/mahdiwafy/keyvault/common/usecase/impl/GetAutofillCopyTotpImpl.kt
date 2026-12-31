package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillCopyTotp
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillCopyTotpImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutofillCopyTotp {
    private val sharedFlow = settingsReadRepository.getAutofillCopyTotp()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
