package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillKeyboardSwitchBack

class PutAutofillKeyboardSwitchBackImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillKeyboardSwitchBack {
    override fun invoke(switchBack: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAutofillKeyboardSwitchBack(switchBack)
}
