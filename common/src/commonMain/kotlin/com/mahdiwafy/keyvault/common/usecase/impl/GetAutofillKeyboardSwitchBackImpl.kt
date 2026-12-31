package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillKeyboardSwitchBack
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillKeyboardSwitchBackImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAutofillKeyboardSwitchBack {
    private val sharedFlow = settingsReadRepository.getAutofillKeyboardSwitchBack()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
