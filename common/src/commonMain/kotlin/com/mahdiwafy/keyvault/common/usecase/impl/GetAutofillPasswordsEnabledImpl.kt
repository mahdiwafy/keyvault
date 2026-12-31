package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillPasskeysEnabled
import com.mahdiwafy.keyvault.common.usecase.GetAutofillPasswordsEnabled
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillPasswordsEnabledImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutofillPasswordsEnabled {
    private val sharedFlow = settingsReadRepository.getAdvertisePasswordsSupport()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
