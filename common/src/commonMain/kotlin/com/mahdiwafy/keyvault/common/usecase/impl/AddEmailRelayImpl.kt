package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.DGeneratorEmailRelay
import com.mahdiwafy.keyvault.common.service.relays.repo.GeneratorEmailRelayRepository
import com.mahdiwafy.keyvault.common.usecase.AddEmailRelay

class AddEmailRelayImpl(
    private val generatorEmailRelayRepository: GeneratorEmailRelayRepository,
) : AddEmailRelay {
    override fun invoke(model: DGeneratorEmailRelay) = generatorEmailRelayRepository
        .put(model)
}
