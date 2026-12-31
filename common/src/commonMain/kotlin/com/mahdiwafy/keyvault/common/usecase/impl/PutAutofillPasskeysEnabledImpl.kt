package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillPasskeysEnabled

class PutAutofillPasskeysEnabledImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillPasskeysEnabled {
    override fun invoke(advertisePasskeysSupport: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAdvertisePasskeysSupport(advertisePasskeysSupport)
}
