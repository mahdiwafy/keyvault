package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutNavLabel

class PutNavLabelImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutNavLabel {
    override fun invoke(visible: Boolean): IO<Unit> = settingsReadWriteRepository
        .setNavLabel(visible)
}
