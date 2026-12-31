package com.mahdiwafy.keyvault.common.service.hibp.breaches.all.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.hibp.HibpRepository
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.BreachesRemoteDataSource
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup

class BreachesRemoteDataSourceImpl(
    private val hibpRepository: HibpRepository,
) : BreachesRemoteDataSource {
    override fun get(): IO<HibpBreachGroup> = hibpRepository.getBreaches()
}
