package com.mahdiwafy.keyvault.common.service.filter.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.filter.RemoveCipherFilterById
import com.mahdiwafy.keyvault.common.service.filter.repo.CipherFilterRepository

class RemoveCipherFilterByIdImpl(
    private val cipherFilterRepository: CipherFilterRepository,
) : RemoveCipherFilterById {
    override fun invoke(
        ids: Set<Long>,
    ): IO<Unit> = cipherFilterRepository
        .removeByIds(ids)
}
