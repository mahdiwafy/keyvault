package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.NavAnimation
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetNavAnimation
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class GetNavAnimationImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetNavAnimation {
    private val sharedFlow = settingsReadRepository.getNavAnimation()
        .map { it ?: NavAnimation.default }
        .distinctUntilChanged()
        .stateIn(
            scope = GlobalScope,
            started = SharingStarted.Eagerly,
            initialValue = NavAnimation.default,
        )

    override fun invoke() = sharedFlow
}
