package com.mahdiwafy.keyvault.common.service.filter.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.filter.AddCipherFilter
import com.mahdiwafy.keyvault.common.service.filter.model.AddCipherFilterRequest
import com.mahdiwafy.keyvault.common.service.filter.repo.CipherFilterRepository

class AddCipherFilterImpl(
    private val cipherFilterRepository: CipherFilterRepository,
) : AddCipherFilter {
    override fun invoke(
        request: AddCipherFilterRequest,
    ): IO<Unit> = cipherFilterRepository
        .post(data = request)
}
