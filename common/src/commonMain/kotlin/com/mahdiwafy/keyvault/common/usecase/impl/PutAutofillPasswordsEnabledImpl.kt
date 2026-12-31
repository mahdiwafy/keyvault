package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillPasskeysEnabled
import com.mahdiwafy.keyvault.common.usecase.PutAutofillPasswordsEnabled

class PutAutofillPasswordsEnabledImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillPasswordsEnabled {
    override fun invoke(advertisePasswordsSupport: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAdvertisePasswordsSupport(advertisePasswordsSupport)
}
