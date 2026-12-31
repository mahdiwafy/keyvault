package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.NavAnimation
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutNavAnimation

class PutNavAnimationImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutNavAnimation {
    override fun invoke(navAnimation: NavAnimation?): IO<Unit> = settingsReadWriteRepository
        .setNavAnimation(navAnimation)
}
