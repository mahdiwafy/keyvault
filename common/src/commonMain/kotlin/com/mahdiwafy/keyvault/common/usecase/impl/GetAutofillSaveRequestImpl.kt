package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAutofillSaveRequest
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAutofillSaveRequestImpl(
    settingsReadRepository: SettingsReadRepository,
    private val getCanWrite: GetCanWrite,
) : GetAutofillSaveRequest {
    private val sharedFlow = settingsReadRepository.getAutofillSaveRequest()
        .distinctUntilChanged()

    override fun invoke() = combine(
        sharedFlow,
        getCanWrite(),
    ) { saveRequest, canWrite ->
        saveRequest && canWrite
    }
}
