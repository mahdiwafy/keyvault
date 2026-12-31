package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetConcealFields
import kotlinx.coroutines.flow.distinctUntilChanged

class GetConcealFieldsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetConcealFields {
    private val sharedFlow = settingsReadRepository.getConcealFields()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
