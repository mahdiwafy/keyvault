package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.DGeneratorEmailRelay
import com.mahdiwafy.keyvault.common.model.DGlobalUrlOverride
import com.mahdiwafy.keyvault.common.service.relays.repo.GeneratorEmailRelayRepository
import com.mahdiwafy.keyvault.common.service.urloverride.UrlOverrideRepository
import com.mahdiwafy.keyvault.common.usecase.AddEmailRelay
import com.mahdiwafy.keyvault.common.usecase.AddUrlOverride

class AddUrlOverrideImpl(
    private val urlOverrideRepository: UrlOverrideRepository,
) : AddUrlOverride {
    override fun invoke(model: DGlobalUrlOverride) = urlOverrideRepository
        .put(model)
}
