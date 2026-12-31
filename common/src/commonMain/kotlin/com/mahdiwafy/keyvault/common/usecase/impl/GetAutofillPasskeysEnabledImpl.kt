package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillPasskeysEnabled
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillPasskeysEnabledImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutofillPasskeysEnabled {
    private val sharedFlow = settingsReadRepository.getAdvertisePasskeysSupport()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
