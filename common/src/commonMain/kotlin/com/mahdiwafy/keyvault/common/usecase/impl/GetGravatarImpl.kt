package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetGravatar
import com.mahdiwafy.keyvault.common.usecase.GetKeepScreenOn
import kotlinx.coroutines.flow.distinctUntilChanged

class GetGravatarImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetGravatar {
    private val sharedFlow = settingsReadRepository.getGravatar()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
