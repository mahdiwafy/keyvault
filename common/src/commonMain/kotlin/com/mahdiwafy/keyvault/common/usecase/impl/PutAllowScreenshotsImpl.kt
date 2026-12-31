package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AllowScreenshots
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAllowScreenshots

class PutAllowScreenshotsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAllowScreenshots {
    override fun invoke(allowScreenshots: AllowScreenshots): IO<Unit> = settingsReadWriteRepository
        .setAllowScreenshots(allowScreenshots)
}
