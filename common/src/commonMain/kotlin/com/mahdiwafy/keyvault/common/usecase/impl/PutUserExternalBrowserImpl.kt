package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutUseExternalBrowser

class PutUserExternalBrowserImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutUseExternalBrowser {
    override fun invoke(useExternalBrowser: Boolean): IO<Unit> = settingsReadWriteRepository
        .setUseExternalBrowser(useExternalBrowser)
}
