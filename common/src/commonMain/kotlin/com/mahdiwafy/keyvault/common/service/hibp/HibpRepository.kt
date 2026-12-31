package com.mahdiwafy.keyvault.common.service.hibp

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachGroup
import com.mahdiwafy.keyvault.provider.bitwarden.entity.HibpBreachResponse

interface HibpRepository {
    fun getBreaches(): IO<HibpBreachGroup>

    fun getBreachedAccount(
        username: String,
        apiToken: String,
    ): IO<List<HibpBreachResponse>>

    fun getSubscriptionStatus(
        apiToken: String,
    ): IO<Unit>

    fun getPwnedPasswordOccurrences(
        passwordSha1Hash: String,
    ): IO<Int>
}
