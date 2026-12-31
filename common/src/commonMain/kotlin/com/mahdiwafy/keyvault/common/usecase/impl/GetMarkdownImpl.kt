package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetMarkdown
import kotlinx.coroutines.flow.distinctUntilChanged

class GetMarkdownImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetMarkdown {
    private val sharedFlow = settingsReadRepository.getMarkdown()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
