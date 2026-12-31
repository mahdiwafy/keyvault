package com.mahdiwafy.keyvault.common.service.filter.impl

import com.mahdiwafy.keyvault.common.model.DCipherFilter
import com.mahdiwafy.keyvault.common.model.DFilter
import com.mahdiwafy.keyvault.common.service.filter.GetCipherFilters
import com.mahdiwafy.keyvault.common.service.filter.repo.CipherFilterRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetCipherFiltersImpl(
    private val cipherFilterRepository: CipherFilterRepository,
) : GetCipherFilters {
    override fun invoke(): Flow<List<DCipherFilter>> = cipherFilterRepository.get()
}
