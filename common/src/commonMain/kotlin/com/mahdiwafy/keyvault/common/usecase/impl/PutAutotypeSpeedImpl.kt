package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AutotypeSpeed
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutotypeSpeed

class PutAutotypeSpeedImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutotypeSpeed {
    override fun invoke(speed: AutotypeSpeed): IO<Unit> = settingsReadWriteRepository
        .setAutotypeSpeed(speed)
}
