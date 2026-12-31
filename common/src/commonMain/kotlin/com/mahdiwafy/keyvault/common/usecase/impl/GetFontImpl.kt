package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AppFont
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetFont
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class GetFontImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetFont {
    private val sharedFlow = settingsReadRepository.getFont()
        .distinctUntilChanged()

    override fun invoke(): Flow<AppFont?> = sharedFlow
}
