package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.state.StateRepository
import com.mahdiwafy.keyvault.common.usecase.GetScreenState

class GetScreenStateImpl(
    private val stateRepository: StateRepository,
) : GetScreenState {
    override fun invoke(key: String) = stateRepository.get(key)
}
