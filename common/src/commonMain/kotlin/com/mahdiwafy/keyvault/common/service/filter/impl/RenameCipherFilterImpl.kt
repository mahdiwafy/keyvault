package com.mahdiwafy.keyvault.common.service.filter.impl

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.filter.RenameCipherFilter
import com.mahdiwafy.keyvault.common.service.filter.model.RenameCipherFilterRequest
import com.mahdiwafy.keyvault.common.service.filter.repo.CipherFilterRepository

class RenameCipherFilterImpl(
    private val cipherFilterRepository: CipherFilterRepository,
) : RenameCipherFilter {
    override fun invoke(
        model: RenameCipherFilterRequest,
    ) = ioEffect {
        val name = model.name
        cipherFilterRepository
            .patch(
                id = model.id,
                name = name,
            )
            .bind()
    }
}
