package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.watchtower.ServicePwnedDisabledException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.BreachesRepository
import com.mahdiwafy.keyvault.common.usecase.GetBreaches
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedServices
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup

class GetBreachesImpl(
    private val breachesRepository: BreachesRepository,
    private val getCheckPwnedServices: GetCheckPwnedServices,
) : GetBreaches {
    override fun invoke(forceRefresh: Boolean): IO<HibpBreachGroup> = getCheckPwnedServices()
        .toIO()
        .flatMap { enabled ->
            if (!enabled) {
                val e = ServicePwnedDisabledException()
                return@flatMap ioRaise(e)
            }

            breachesRepository.get(forceRefresh = forceRefresh)
        }
}
