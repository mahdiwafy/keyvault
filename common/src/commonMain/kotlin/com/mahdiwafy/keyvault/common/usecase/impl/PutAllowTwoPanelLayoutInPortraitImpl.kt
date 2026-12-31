package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAllowTwoPanelLayoutInPortrait

class PutAllowTwoPanelLayoutInPortraitImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAllowTwoPanelLayoutInPortrait {
    override fun invoke(allow: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAllowTwoPanelLayoutInPortrait(allow)
}
