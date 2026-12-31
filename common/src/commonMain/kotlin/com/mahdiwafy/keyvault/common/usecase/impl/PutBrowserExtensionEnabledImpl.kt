package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutBrowserExtensionEnabled

class PutBrowserExtensionEnabledImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutBrowserExtensionEnabled {
    override fun invoke(enabled: Boolean): IO<Unit> = settingsReadWriteRepository
        .setBrowserExtensionEnabled(enabled)
}
