package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutWebsiteIcons

class PutWebsiteIconsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutWebsiteIcons {
    override fun invoke(websiteIcons: Boolean): IO<Unit> = settingsReadWriteRepository
        .setWebsiteIcons(websiteIcons)
}
