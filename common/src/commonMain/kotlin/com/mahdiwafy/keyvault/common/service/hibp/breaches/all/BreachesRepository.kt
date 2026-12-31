package com.mahdiwafy.keyvault.common.service.hibp.breaches.all

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup

interface BreachesRepository {
    fun get(
        forceRefresh: Boolean = false,
    ): IO<HibpBreachGroup>
}
